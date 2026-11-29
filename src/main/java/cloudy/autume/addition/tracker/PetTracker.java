package cloudy.autume.addition.tracker;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PetTracker {
    private static final Pattern TAB_NAME = Pattern.compile("^\\[Lvl ([\\d,]+)] (?:\\[\\d+✦] )?([\\w -]+?)(?: ✦)?$");
    private static final Pattern TAB_XP = Pattern.compile("^(?:(MAX LEVEL)|(?:\\+)?([\\d,.kKmMbBtT]+)(?:/([\\d,.kKmMbBtT]+))? XP(?: \\(([\\d.]+)%\\))?)$");
    private static final Pattern TAB_OVERFLOW_XP = Pattern.compile("^\\+([\\d,.kKmMbBtT]+) XP$");
    private static final Pattern AUTOPET = Pattern.compile("^Autopet equipped your \\[Lvl (\\d+)] (?:\\[\\d+✦] )?([\\w -]+?)(?: ✦)?! VIEW RULE(?: \\(\\d+\\))?$");
    private static final Pattern SUMMON = Pattern.compile("^You summoned your (.+?)(?: ✦)?!$");
    private static final Pattern DESPAWN = Pattern.compile("^You despawned your (?:.+?|pet)!$", Pattern.CASE_INSENSITIVE);

    private static final long TRANSFER_MESSAGE_TTL = TimeUnit.SECONDS.toNanos(15);
    private static final long TAB_SETTLE_TIME = TimeUnit.SECONDS.toNanos(4);
    private static final PetDungeonRejoinCache REJOIN_CACHE = new PetDungeonRejoinCache(
            FabricLoader.getInstance().getConfigDir().resolve("qcloudy-pet-rejoin.json"));
    private static PetSnapshot current;
    private static Selection selection = Selection.NONE;
    private static RejoinScope rejoinScope;
    private static boolean confirmedSkyBlockSession;
    private static Boolean riftContext;
    private static String profile = "";
    private static TimedChange pending;
    private static TimedChange lastChat;

    private enum Selection { NONE, LIVE, REJOIN }
    private record RejoinScope(PetDungeonRejoinCache cache, PetDungeonRejoinCache.Dungeon dungeon) {}

    private record PetChange(String name, String level, boolean skin) {
        boolean despawn() { return name.isEmpty(); }
    }

    private record TimedChange(PetChange change, long at) {}

    private PetTracker() {
    }

    public static void onChat(String raw, boolean overlay) {
        if (overlay) return;
        acceptSystemMessage(raw, LocationTracker.isSkyBlock(), HypixelSessionTracker.isHypixelConfirmed(),
                authoritativeOtherMode(), System.nanoTime());
    }

    static void acceptSystemMessage(String raw, boolean skyBlock, boolean confirmedHypixel,
                                    boolean otherMode, long now) {
        if (otherMode) return;
        PetChange change = parseChat(raw);
        if (change == null) return;
        if (skyBlock) {
            confirmedSkyBlockSession = true;
            pending = null;
            applyChat(change, now);
        } else if (confirmedHypixel || confirmedSkyBlockSession) {
            // Autopet can be sent before the new world's sidebar/location is ready.
            // Keep only the latest explicit system change, never the whole message.
            pending = new TimedChange(change, now);
        }
    }

    public static void updateContext(Minecraft client) {
        updateContext(LocationTracker.isSkyBlock(), authoritativeOtherMode(), LocationTracker.isRift(), System.nanoTime());
        reconcileDungeonRejoin(REJOIN_CACHE, confirmedDungeon(client), System.currentTimeMillis());
    }

    private static PetDungeonRejoinCache.Dungeon confirmedDungeon(Minecraft client) {
        if (client.player == null || client.level == null) return null;
        var server = client.getCurrentServer();
        boolean alpha = server != null && (server.ip.equalsIgnoreCase("alpha.hypixel.net")
                || server.ip.equalsIgnoreCase("alpha.hypixel.net:25565"));
        return dungeonKey(client.getUser().getProfileId(), HypixelSessionTracker.isSkyBlockConfirmed(),
                HypixelSessionTracker.mode(), HypixelSessionTracker.serverName(), alpha);
    }

    static PetDungeonRejoinCache.Dungeon dungeonKey(UUID account, boolean confirmedSkyBlock,
                                                    String mode, String instance, boolean alpha) {
        // The Mod API mode "dungeon_hub" must not shadow the actual run's cache.
        if (!confirmedSkyBlock || !"dungeon".equalsIgnoreCase(mode) || account == null
                || instance == null || !instance.matches("[a-zA-Z0-9_-]{1,64}")) return null;
        return new PetDungeonRejoinCache.Dungeon(account, instance, alpha);
    }

    static void reconcileDungeonRejoin(PetDungeonRejoinCache cache, PetDungeonRejoinCache.Dungeon dungeon, long now) {
        if (dungeon == null) {
            onWorldChange();
            return;
        }
        RejoinScope previous = rejoinScope;
        rejoinScope = new RejoinScope(cache, dungeon);
        if (!rejoinScope.equals(previous)) clearRecovery();
        if (selection == Selection.LIVE) {
            cache.checkpoint(dungeon, profile, current, now, false);
            return;
        }
        current = cache.restore(dungeon, profile, now);
        selection = current == null ? Selection.NONE : Selection.REJOIN;
    }

    public static void onWorldChange() {
        rejoinScope = null;
        clearRecovery();
    }

    public static void checkpointDungeonDisconnect() {
        checkpointLive(System.currentTimeMillis(), true);
    }

    private static void clearRecovery() {
        if (selection != Selection.REJOIN) return;
        current = null;
        selection = Selection.NONE;
    }

    public static boolean recoveredFromRejoin() {
        return selection == Selection.REJOIN;
    }

    private static void noteLiveSelection() {
        selection = Selection.LIVE;
        checkpointLive(System.currentTimeMillis(), false);
    }

    private static void checkpointLive(long now, boolean flush) {
        if (rejoinScope != null && selection == Selection.LIVE) {
            rejoinScope.cache().checkpoint(rejoinScope.dungeon(), profile, current, now, flush);
        }
    }

    private static boolean authoritativeOtherMode() {
        String type = HypixelSessionTracker.serverType();
        return HypixelSessionTracker.hasAuthoritativeLocation() && !type.isBlank()
                && !type.equalsIgnoreCase("SKYBLOCK");
    }

    static void updateContext(boolean skyBlock, boolean otherMode, boolean rift, long now) {
        if (otherMode) {
            if (confirmedSkyBlockSession || pending != null || current != null) {
                reset();
                PetSkinTracker.reset();
            }
            return;
        }
        if (pending != null && !fresh(pending, now, TRANSFER_MESSAGE_TTL)) pending = null;
        if (!skyBlock) return;

        confirmedSkyBlockSession = true;
        if (riftContext != null && riftContext != rift) {
            current = null;
            selection = Selection.NONE;
            rejoinScope = null;
            lastChat = null;
            PetSkinTracker.reset();
        }
        riftContext = rift;
        if (pending == null) return;
        PetChange change = pending.change();
        pending = null;
        applyChat(change, now);
    }

    static void observeProfile(String observed) {
        if (observed == null || observed.isBlank()) return;
        if (!profile.isEmpty() && !observed.equalsIgnoreCase(profile)) {
            if (rejoinScope != null) rejoinScope.cache().discard(rejoinScope.dungeon());
            current = null;
            selection = Selection.NONE;
            pending = null;
            lastChat = null;
            PetSkinTracker.reset();
        }
        profile = observed;
    }

    static void updateFromChat(String message) {
        PetChange change = parseChat(message);
        if (change != null) applyChat(change, System.nanoTime());
    }

    private static PetChange parseChat(String raw) {
        if (raw == null || raw.length() > 225) return null;
        String message = ChatFormatting.stripFormatting(raw).replace(' ', ' ').strip();
        Matcher autoPet = AUTOPET.matcher(message);
        if (autoPet.matches()) return new PetChange(autoPet.group(2), autoPet.group(1), message.contains("✦"));
        Matcher summon = SUMMON.matcher(message);
        if (summon.matches()) return new PetChange(summon.group(1), "", message.contains("✦"));
        return DESPAWN.matcher(message).matches() ? new PetChange("", "", false) : null;
    }

    private static void applyChat(PetChange change, long now) {
        lastChat = new TimedChange(change, now);
        if (change.despawn()) {
            current = null;
            noteLiveSelection();
            return;
        }
        String name = change.name();
        String level = change.level().isEmpty()
                ? current != null && current.name().equalsIgnoreCase(name) ? current.level() : "?"
                : change.level();
        current = snapshot(name, level, "", "", "", false, "",
                rememberedColor(name), rememberedTier(name), rememberedInstanceId(name));
        PetSkinTracker.noteSkinMarker(name, change.skin());
        noteLiveSelection();
    }

    private static boolean fresh(TimedChange change, long now, long maxAge) {
        long delta = now - change.at();
        return delta >= 0 && delta < maxAge;
    }

    private static boolean acceptsTabName(String observed, long now) {
        return lastChat == null || !fresh(lastChat, now, TAB_SETTLE_TIME)
                || normalize(lastChat.change().name()).equals(normalize(observed));
    }

    public static void updateFromTab(List<String> lines) {
        updateFromTab(lines, List.of());
    }

    public static void updateFromTab(List<String> lines, List<Component> components) {
        updateFromTab(lines, components, System.nanoTime());
    }

    static void updateFromTab(List<String> lines, List<Component> components, long now) {
        for (int index = 0; index < lines.size(); index++) {
            if (!lines.get(index).trim().equalsIgnoreCase("Pet:")) continue;
            if (index + 1 >= lines.size()) return;
            String petLine = lines.get(index + 1).trim();
            if (petLine.equalsIgnoreCase("No pet selected")) {
                if (acceptsTabName("", now)) {
                    current = null;
                    noteLiveSelection();
                }
                return;
            }
            Matcher name = TAB_NAME.matcher(petLine);
            if (!name.matches()) return;

            String petName = name.group(2);
            if (!acceptsTabName(petName, now)) return;
            PetSkinTracker.noteSkinMarker(petName, petLine.contains("✦"));
            int rememberedColor = rememberedColor(petName);
            ColorEvidence colorEvidence = index + 1 < components.size()
                    ? findNameColor(components.get(index + 1), petName, rememberedColor)
                    : new ColorEvidence(rememberedColor, false);
            PetTier tier = rememberedTier(petName);
            if (tier == PetTier.UNKNOWN && colorEvidence.observed()) {
                tier = PetTier.fromObservedColor(colorEvidence.color());
            }
            String instanceId = rememberedInstanceId(petName);

            String xpLine = index + 2 < lines.size() ? lines.get(index + 2).trim() : "";
            Matcher xp = TAB_XP.matcher(xpLine);
            if (xp.matches()) {
                boolean max = xp.group(1) != null;
                String overflow = "";
                for (int detail = index + 2; detail < Math.min(lines.size(), index + 6); detail++) {
                    Matcher overflowMatcher = TAB_OVERFLOW_XP.matcher(lines.get(detail).trim());
                    if (overflowMatcher.matches()) overflow = overflowMatcher.group(1);
                }
                current = snapshot(petName, name.group(1),
                        value(xp.group(2)), value(xp.group(3)), value(xp.group(4)), max, overflow,
                        colorEvidence.color(), tier, instanceId);
            } else {
                current = snapshot(petName, name.group(1), "", "", "", false, "",
                        colorEvidence.color(), tier, instanceId);
            }
            noteLiveSelection();
            return;
        }
    }

    public static PetSnapshot current() {
        return current;
    }

    public static void reset() {
        current = null;
        selection = Selection.NONE;
        rejoinScope = null;
        confirmedSkyBlockSession = false;
        riftContext = null;
        profile = "";
        pending = null;
        lastChat = null;
    }

    /** Restores identity only from the already-open Pets menu's confirmed active entry. */
    static boolean observeActiveMenu(Component itemTitle, PetSkinTracker.PetInfo info) {
        if (info == null || info.type() == null || info.type().isBlank()) return false;
        String type = normalize(info.type());
        if (!type.matches("[a-z0-9]+(?:_[a-z0-9]+)*")) return false;
        if (!acceptsTabName(type, System.nanoTime())) return false;
        PetSnapshot old = current;
        boolean sameType = old != null && normalize(old.name()).equals(type);
        boolean differentInstance = sameType && !old.instanceId().isBlank() && !info.instanceId().isBlank()
                && !old.instanceId().equals(info.instanceId());
        Matcher label = TAB_NAME.matcher(itemTitle.getString().strip());
        boolean knownLabel = label.matches() && normalize(label.group(2)).equals(type);
        if (selection != Selection.REJOIN && sameType && !differentInstance && (!knownLabel || old.level().equals(label.group(1)))
                && (old.maxLevel() || !old.currentXp().isBlank())) {
            noteMetadata(info.type(), info.tier(), info.instanceId());
            noteLiveSelection();
            return true;
        }

        String name = knownLabel ? label.group(2) : sameType ? old.name() : displayName(type);
        String level = knownLabel ? label.group(1) : sameType && !differentInstance ? old.level() : "?";
        int color = findNameColor(itemTitle, name, rememberedColor(name)).color();
        double exp = info.experience();
        String xp = Double.isFinite(exp) && exp > 0 ? BigDecimal.valueOf(exp).toPlainString() : "";
        current = snapshot(name, level, xp, "", "", false, "", color, info.tier(), info.instanceId());
        noteLiveSelection();
        return true;
    }

    private static String displayName(String type) {
        StringBuilder label = new StringBuilder();
        for (String word : type.split("_")) {
            if (!label.isEmpty()) label.append(' ');
            label.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return label.toString();
    }

    /** Applies metadata received from the active pet's petInfo payload. */
    static void noteMetadata(String petName, PetTier tier, String instanceId) {
        if (current == null || !normalize(current.name()).equals(normalize(petName))) return;
        PetTier receivedTier = tier == null ? PetTier.UNKNOWN : tier;
        String receivedInstance = instanceId == null ? "" : instanceId;
        current = current.withMetadata(receivedTier, receivedInstance);
    }

    private static String value(String string) {
        return string == null ? "" : string;
    }

    private static String normalize(String name) {
        return name == null ? "" : name.trim().toLowerCase(Locale.ROOT)
                .replace('-', '_').replace(' ', '_');
    }

    private static int rememberedColor(String name) {
        return current != null && current.name().equalsIgnoreCase(name) ? current.rarityColor() : 0xFFFFFF;
    }

    private static PetTier rememberedTier(String name) {
        if (current != null && current.name().equalsIgnoreCase(name)
                && current.tier() != PetTier.UNKNOWN) return current.tier();
        return PetSkinTracker.currentDetails(name).tier();
    }

    private static String rememberedInstanceId(String name) {
        return current != null && current.name().equalsIgnoreCase(name) ? current.instanceId() : "";
    }

    private static ColorEvidence findNameColor(Component component, String petName, int fallback) {
        ColorEvidence result = new ColorEvidence(fallback, false);
        if (component.getString().contains(petName) && component.getStyle().getColor() != null) {
            result = new ColorEvidence(component.getStyle().getColor().getValue(), true);
        }
        for (Component sibling : component.getSiblings()) {
            if (!sibling.getString().contains(petName)) continue;
            ColorEvidence nested = findNameColor(sibling, petName, result.color());
            if (nested.observed()) result = nested;
        }
        return new ColorEvidence(result.color() & 0xFFFFFF, result.observed());
    }

    private static PetSnapshot snapshot(String name, String level, String currentXp, String nextXp,
                                        String percentage, boolean maxLevel, String overflowXp,
                                        int rarityColor, PetTier tier, String instanceId) {
        return new PetSnapshot(name, level, currentXp, nextXp, percentage, maxLevel, overflowXp,
                rarityColor, tier, instanceId);
    }

    public record PetSnapshot(String name, String level, String currentXp, String nextXp,
                              String percentage, boolean maxLevel, String overflowXp, int rarityColor,
                              PetTier tier, String instanceId) {
        public PetSnapshot {
            tier = tier == null ? PetTier.UNKNOWN : tier;
            instanceId = instanceId == null ? "" : instanceId;
        }

        public PetSnapshot(String name, String level, String currentXp, String nextXp,
                           String percentage, boolean maxLevel, String overflowXp, int rarityColor) {
            this(name, level, currentXp, nextXp, percentage, maxLevel, overflowXp, rarityColor,
                    PetTier.fromObservedColor(rarityColor), "");
        }

        public PetSnapshot(String name, String level, String currentXp, String nextXp,
                           String percentage, boolean maxLevel, int rarityColor) {
            this(name, level, currentXp, nextXp, percentage, maxLevel, "", rarityColor,
                    PetTier.fromObservedColor(rarityColor), "");
        }

        PetSnapshot withMetadata(PetTier receivedTier, String receivedInstanceId) {
            PetTier nextTier = receivedTier == PetTier.UNKNOWN ? tier : receivedTier;
            String nextInstance = receivedInstanceId == null || receivedInstanceId.isBlank()
                    ? instanceId : receivedInstanceId;
            return new PetSnapshot(name, level, currentXp, nextXp, percentage, maxLevel, overflowXp,
                    rarityColor, nextTier, nextInstance);
        }
    }

    private record ColorEvidence(int color, boolean observed) {
    }
}
