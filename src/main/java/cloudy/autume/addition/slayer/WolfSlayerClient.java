package cloudy.autume.addition.slayer;

import cloudy.autume.addition.config.ConfigManager;
import cloudy.autume.addition.config.ModConfig;
import cloudy.autume.addition.i18n.ModText;
import cloudy.autume.addition.slayer.WolfSlayerContext.Context;
import cloudy.autume.addition.tracker.HypixelSessionTracker;
import cloudy.autume.addition.tracker.LocationTracker;
import cloudy.autume.addition.tracker.TabListTracker;
import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import static cloudy.autume.addition.compat.MinecraftClientCompat.clientDestination;
import static cloudy.autume.addition.slayer.WolfSlayerEvidence.*;

/** Slow quest/ownership discovery and per-tick P1/P2 checks on the confirmed encounter. */
public final class WolfSlayerClient {
    private static final WolfSlayerState STATE = new WolfSlayerState();
    private static final WolfBossBodyTracker TINT = new WolfBossBodyTracker();
    private static final SvenP2Report REPORT = new SvenP2Report();
    private static final SvenP2Tracker P2 = new SvenP2Tracker(REPORT);
    // Adds are never eligible for the original boss tint.
    private static final Pattern ADD_NAME = Pattern.compile(
            "\\b" + SUMMON_NAMES + "\\b",
            Pattern.CASE_INSENSITIVE);
    private static final WolfSlayerDiagnostics DEBUG = new WolfSlayerDiagnostics();
    private static final double RADIUS = 24.0;
    private static int interval;
    private static Object currentLevel;
    private static String server = "";
    private static boolean active;
    private static boolean refreshPair;
    private static boolean watchingT5;
    private static boolean checkedNamePacket;
    private static boolean checkedOwnerPacket;
    private static String binding = "WAIT_QUEST";

    enum Stage {
        NO_WORLD, ALL_HIGHLIGHTS_OFF, EXCLUDED_MODE, SKYBLOCK_NOT_CONFIRMED,
        NO_WOLF_QUEST, QUEST_PHASE_UNREADABLE, SPAWN_PROGRESS, COCOON_WAIT, BOSS_OWNER_NOT_CONFIRMED,
        BOSS_BODY_NOT_CONFIRMED, BOSS_CONFIRMED, CYAN_ACTIVE, P1_TRACKING, P2_TRACKING, ENDED
    }

    record Health(Stage stage, Context context, Source source) {}
    private static Health health = new Health(Stage.NO_WORLD, Context.UNCONFIRMED, Source.NONE);

    private WolfSlayerClient() {}

    private static void report(Stage stage, Context context, Source source, long now) {
        Health next = new Health(stage, context, source);
        if (!next.equals(health)) {
            health = next;
            DEBUG.readiness(health, now);
        }
    }

    public static void tick(Minecraft client) {
        ModConfig.WolfSlayer config = ConfigManager.get().wolfSlayer;
        WolfSlayerTags.beginTick(client, config.hideExtraTags);
        long now = System.nanoTime();
        DEBUG.tick();
        if (client.player == null || client.level == null) {
            if (active) reset(WolfSlayerDiagnostics.Signal.CONTEXT, false);
            report(Stage.NO_WORLD, Context.UNCONFIRMED, Source.NONE, now);
            return;
        }
        if (LocationTracker.isDungeon() || LocationTracker.isRift()) {
            if (active) reset(WolfSlayerDiagnostics.Signal.CONTEXT, false);
            report(Stage.EXCLUDED_MODE, Context.UNCONFIRMED, Source.NONE, now);
            return;
        }
        if (!config.anyHighlight() && !DEBUG.active(now)) {
            if (active) reset(WolfSlayerDiagnostics.Signal.CONTEXT, false);
            report(Stage.ALL_HIGHLIGHTS_OFF, Context.UNCONFIRMED, Source.NONE, now);
            return;
        }
        String observedServer = HypixelSessionTracker.serverName();
        if (client.level != currentLevel
                || !observedServer.isBlank() && !server.isBlank() && !observedServer.equals(server)) {
            reset(WolfSlayerDiagnostics.Signal.WORLD, false);
            currentLevel = client.level;
        }
        server = observedServer;
        if (!client.player.isAlive()) {
            TINT.reset();
            P2.reset();
            if (STATE.snapshot(now).visible() || STATE.waitingForCocoon()) {
                STATE.endCurrent(Phase.FAILED, now);
                DEBUG.event(WolfSlayerDiagnostics.Signal.DEATH, now);
            } else STATE.invalidateCocoon(now);
            REPORT.finish(SvenP2Report.End.DEATH);
            report(Stage.ENDED, health.context(), health.source(), now);
            return;
        }
        // A completed sidebar can arrive before the entity removal or game message.
        // On a live possession, consume that boundary before another selection or draw.
        // New public name metadata can also request early acquisition.
        if (++interval >= 5 || refreshPair || (P2.trackingPossession() || P2.flight().armed()) && sidebarEnded(client)) scanQuest(client, config, now);
        checkedNamePacket = false;
        checkedOwnerPacket = false;
        if (config.enabled && active) {
            P2.tick(client);
            if (DEBUG.active(now)) DEBUG.possession(P2.details(), now);
        } else P2.reset();
    }

    private static boolean sidebarEnded(Minecraft client) {
        Sidebar current = sidebar(LocationTracker.liveSlayerRows(client));
        return current != null && (current.phase() == Phase.COMPLETED || current.phase() == Phase.SPAWNING);
    }

    static boolean alphaHost(Minecraft client) {
        var info = client.getCurrentServer();
        return info != null && (info.ip.equalsIgnoreCase("alpha.hypixel.net")
                || info.ip.equalsIgnoreCase("alpha.hypixel.net:25565"));
    }

    private static void scanQuest(Minecraft client, ModConfig.WolfSlayer config, long now) {
        interval = 0;
        refreshPair = false;
        List<String> rows = LocationTracker.liveSlayerRows(client);
        boolean alphaHost = alphaHost(client);
        Context context = WolfSlayerContext.resolve(LocationTracker.isSkyBlock(),
                HypixelSessionTracker.serverType(), alphaHost, rows);
        if (context == Context.UNCONFIRMED) {
            if (active) reset(WolfSlayerDiagnostics.Signal.CONTEXT, false);
            report(Stage.SKYBLOCK_NOT_CONFIRMED, context, Source.NONE, now);
            return;
        }
        active = true;
        Reading reading = selectQuest(rows, () -> TabListTracker.liveDisplayLines(client), STATE.waitingForCocoon());
        if (reading.otherQuest()) STATE.invalidateCocoon(now);
        // A Tab progress widget can lag behind the sidebar during a spawn. Do not let an
        // old kill count erase a confirmed local pair when only the phase line changed.
        BossScan preliminary = null;
        if (reading.source() == Source.TAB && reading.wolf().phase() == Phase.SPAWNING && config.enabled) {
            Sidebar current = sidebar(rows);
            if (current != null && current.phase() == Phase.QUEST_ACTIVE
                    && current.quest().variant() == Variant.PACKMASTER_SOUL
                    && current.quest().equals(reading.wolf().quest())) {
                preliminary = observeBoss(client, current.quest(), true);
                if (preliminary.boss() != null || P2.hasBody()) reading = new Reading(current, Source.SIDEBAR);
            }
        }
        Sidebar sidebar = reading.wolf();
        boolean solve = config.enabled && sidebar != null && sidebar.quest().variant() == Variant.PACKMASTER_SOUL;
        watchingT5 = solve && sidebar.phase() != Phase.COMPLETED;
        BossScan scan = null;
        if (sidebar != null && (sidebar.phase() == Phase.BOSS_DETECTED || sidebar.phase() == Phase.QUEST_ACTIVE)
                && (config.enabled || DEBUG.active(now))) {
            scan = preliminary != null ? preliminary : observeBoss(client, sidebar.quest(), solve);
        }
        var candidate = config.enabled && scan != null && scan.boss() != null ? bossBody(client, scan) : null;
        var state = STATE.observe(sidebar, scan == null ? null : scan.boss(),
                candidate == null ? null : candidate.id(), now, id -> client.level.getEntity(id) == null);
        if (!config.enabled) STATE.invalidateCocoon(now);
        binding = STATE.waitingForCocoon() ? "WAIT_NEW_BOSS" : scan == null ? "WAIT_QUEST" : scan.binding();
        if (!config.enabled || state.phase() == Phase.COMPLETED || state.phase() == Phase.FAILED
                || state.phase() == Phase.SPAWNING || state.phase() == Phase.COCOONED) {
            TINT.reset();
        } else if (scan == null || state.boss() == null) {
            TINT.suspend();
        } else {
            TINT.observeCandidate(scan.label(), candidate, now);
        }
        if (state.phase() == Phase.COMPLETED) REPORT.finish(SvenP2Report.End.SIDEBAR);
        if (state.phase() == Phase.SPAWNING) REPORT.finish(SvenP2Report.End.RESTART);
        if (solve && scan != null && (state.phase() == Phase.BOSS_ACTIVE
                || state.phase() == Phase.BOSS_DETECTED || state.phase() == Phase.QUEST_ACTIVE)) {
            if (state.boss() != null) REPORT.begin();
            P2.scan(client, state.boss(), scan.marks(), scan.addStands(), TINT.target(now));
            for (ArmorStand status : scan.statuses()) P2.observeStatus(status);
        } else {
            P2.reset();
        }
        Stage stage = P2.trackingPossession() ? Stage.P2_TRACKING
                : P2.flight().armed() ? Stage.P1_TRACKING : switch (state.phase()) {
            case UNKNOWN -> Stage.NO_WOLF_QUEST;
            case QUEST_ACTIVE -> Stage.QUEST_PHASE_UNREADABLE;
            case SPAWNING -> Stage.SPAWN_PROGRESS;
            case COCOONED -> Stage.COCOON_WAIT;
            case BOSS_DETECTED -> Stage.BOSS_OWNER_NOT_CONFIRMED;
            case BOSS_ACTIVE -> !config.enabled ? Stage.BOSS_CONFIRMED
                    : TINT.target(now) == null ? Stage.BOSS_BODY_NOT_CONFIRMED : Stage.CYAN_ACTIVE;
            case COMPLETED, FAILED -> Stage.ENDED;
        };
        report(stage, context, reading.source(), now);
        DEBUG.observe(state, alphaHost, reading.source(), now);
    }

    private record BossScan(Boss boss, Mark label, List<ArmorStand> addStands,
                            List<Mark> marks, List<ArmorStand> statuses, String binding) {}

    private static BossScan observeBoss(Minecraft client, Quest quest, boolean solve) {
        List<Mark> marks = new ArrayList<>();
        var box = client.player.getBoundingBox().inflate(RADIUS);
        List<ArmorStand> adds = new ArrayList<>();
        List<ArmorStand> statuses = solve ? new ArrayList<>() : List.of();
        String player = client.getUser().getName();
        boolean sawTitle = false, sawName = false, sawOwner = false;
        for (ArmorStand stand : client.level.getEntitiesOfClass(ArmorStand.class, box)) {
            if (!stand.isAlive() || !stand.hasCustomName() || client.player.distanceToSqr(stand) > RADIUS * RADIUS) continue;
            var component = stand.getCustomName();
            if (component == null) continue;
            String text = component.getString();
            String owner = owner(text);
            BossLabel label = owner == null ? bossLabel(text) : null;
            if (solve && mobText(text).startsWith("Packmaster Soul")) sawTitle = true;
            if (owner == null && label == null) {
                if (isAddName(text)) adds.add(stand);
                if (solve && SvenP2Solver.vulnerable(text)) statuses.add(stand);
                continue;
            }
            // Invisible stand bodies can carry a visible nametag. Never depend on glowing.
            boolean visible = stand.isCustomNameVisible() && client.player.hasLineOfSight(stand);
            if (visible && label != null && label.name().equals(quest.name())) sawName = true;
            if (visible && player.equalsIgnoreCase(owner)) sawOwner = true;
            // Two visible stands may still be at different points along their client interpolation.
            var point = solve && visible ? clientDestination(stand) : stand.position();
            marks.add(new Mark(stand.getUUID(), stand.getX(), stand.getY(), stand.getZ(), owner, label, visible, point));
        }
        Boss boss = resolveBoss(quest, player, marks);
        // A missing public nameplate is normal during a possession. Keep the observations
        // separate from a positive ownership match. Only a match may start an encounter.
        Mark label = boss == null ? null : marks.stream()
                .filter(mark -> mark.identity().equals(boss.labelId())).findFirst().orElseThrow();
        String reason = boss != null ? "PAIR" : !sawName ? sawTitle ? "NAME_UNREADABLE" : "NO_NAME"
                : !sawOwner ? "NO_OWNER" : "NO_UNIQUE_PAIR";
        return new BossScan(boss, label, adds, marks, statuses, reason);
    }

    private static boolean isAddName(String text) {
        return ADD_NAME.matcher(mobText(text)).find();
    }

    private static WolfBossBodyTracker.Body bossBody(Minecraft client, BossScan scan) {
        Mark label = scan.label();
        var box = new AABB(label.x() - 1, label.y() - 3.25, label.z() - 1,
                label.x() + 1, label.y() + 1, label.z() + 1);
        List<WolfBossBodyTracker.Body> bodies = new ArrayList<>();
        for (Wolf wolf : client.level.getEntitiesOfClass(Wolf.class, box, Wolf::isAlive)) {
            double topY = wolf.getBoundingBox().maxY;
            boolean isAdd = wolf.getCustomName() != null && isAddName(wolf.getCustomName().getString());
            if (!isAdd) {
                for (ArmorStand stand : scan.addStands()) {
                    if (Math.abs(stand.getY() - topY) <= 2.25
                            && Math.hypot(stand.getX() - wolf.getX(), stand.getZ() - wolf.getZ()) <= .60) {
                        isAdd = true;
                        break;
                    }
                }
            }
            boolean visible = !wolf.isInvisible() && client.player.hasLineOfSight(wolf);
            bodies.add(new WolfBossBodyTracker.Body(wolf.getUUID(), wolf.getX(), topY, wolf.getZ(), visible, isAdd));
        }
        return WolfBossBodyTracker.unambiguousBody(label, bodies);
    }

    public enum Highlight { NONE, BODY, PREVIEW, P1_HOST, P2_HOST }

    // Pick exactly one visible entity. Only a confirmed possession changes a Chief's coat.
    public static Highlight highlight(Wolf wolf) {
        if (!ConfigManager.get().wolfSlayer.enabled || wolf.isInvisible() || !wolf.isAlive()
                || wolf.level() != currentLevel) return Highlight.NONE;
        var id = wolf.getUUID();
        if (P2.matches(id)) return Highlight.P2_HOST;
        var flight = P2.flight();
        if (flight.target() != null) return flight.target().id().equals(id) ? Highlight.P1_HOST : Highlight.NONE;
        if (flight.preview() != null) return flight.preview().id().equals(id) ? Highlight.PREVIEW : Highlight.NONE;
        return id.equals(TINT.target(System.nanoTime())) ? Highlight.BODY : Highlight.NONE;
    }

    public static boolean shouldTint(Wolf wolf) {
        var mark = highlight(wolf);
        return mark != Highlight.NONE && mark != Highlight.PREVIEW;
    }

    // The render state can outlive a possession. Never charge an old outline to the next round.
    public static long captureP2(Wolf wolf, boolean outlined) {
        if (!ConfigManager.get().wolfSlayer.enabled || wolf.level() != currentLevel
                || !P2.matches(wolf.getUUID())) return 0;
        long token = REPORT.captureP2(outlined);
        return token == 0 ? -1 : token;
    }

    public static void onP2Tint(long token) {
        if (token > 0) REPORT.tint(token);
    }

    public static void onStandChanged(ArmorStand stand) {
        if (!active || stand.level() != currentLevel || !ConfigManager.get().wolfSlayer.enabled) return;
        P2.observeStatus(stand);
        if (!watchingT5 || !stand.isCustomNameVisible() || !stand.hasCustomName()) return;
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || !client.player.isAlive() || client.player.distanceToSqr(stand) > RADIUS * RADIUS) return;
        String title = stand.getCustomName().getString();
        BossLabel label = !P2.hasBody() && !checkedNamePacket ? bossLabel(title) : null;
        boolean own = !P2.hasBody() && !checkedOwnerPacket && client.getUser().getName().equalsIgnoreCase(owner(title));
        if (own || label != null && label.name().equals("Packmaster Soul")) {
            // The public HP text can be replaced or removed before END_CLIENT_TICK.
            // Either stand may arrive last. Limit to one check per kind of metadata per tick.
            if (own) checkedOwnerPacket = true;
            else checkedNamePacket = true;
            scanQuest(client, ConfigManager.get().wolfSlayer, System.nanoTime());
        }
        if (P2.needsBinding(stand, title, client.getUser().getName())) {
            refreshPair = true;
        }
    }

    public static void onSound(SoundInstance sound) {
        if (active && sound != null && Minecraft.getInstance().isSameThread()) P2.observeSound(sound);
    }

    public static void onParticle(boolean soul, double x, double y, double z) {
        if (active) P2.observeParticle(Minecraft.getInstance(), soul, x, y, z);
    }

    public static int visibleSoulCount() {
        return active ? P2.visibleSoulCount() : -1;
    }

    public static void onSoulBurst(double x, double y, double z) {
        if (active) P2.observeSoulBurst(Minecraft.getInstance(), x, y, z);
    }

    public static void onGameMessage(Component message, boolean overlay) {
        if (!active || message == null) return;
        long now = System.nanoTime();
        String line = clean(message.getString());
        if (line.isEmpty()) return;
        if (!overlay && STATE.onPublicGame(line, now)) {
            if (STATE.waitingForCocoon()) {
                REPORT.finish(SvenP2Report.End.COCOON);
                binding = "WAIT_NEW_BOSS";
                refreshPair = true;
                report(Stage.COCOON_WAIT, health.context(), health.source(), now);
            }
            switch (line) {
                case "SLAYER QUEST STARTED!" -> REPORT.finish(SvenP2Report.End.RESTART);
                case "SLAYER QUEST COMPLETE!" -> REPORT.finish(SvenP2Report.End.COMPLETE);
                case "NICE! SLAYER BOSS SLAIN!" -> REPORT.finish(SvenP2Report.End.SLAIN);
                case "SLAYER QUEST FAILED!" -> REPORT.finish(SvenP2Report.End.FAILED);
                case "Your Slayer Quest has been cancelled!" -> REPORT.finish(SvenP2Report.End.CANCELLED);
                default -> { }
            }
            TINT.reset();
            P2.reset();
        }
        if (!DEBUG.active(now) || STATE.snapshot(now).quest() == null) return;
        // GAME receives system messages; player CHAT is never registered. Persist fixed tags only.
        DEBUG.observePublicText(line, overlay, now);
    }

    public static void onWorldChange() {
        WolfSlayerTags.clear();
        reset(WolfSlayerDiagnostics.Signal.WORLD, false);
    }

    public static void onDisconnect() {
        WolfSlayerTags.clear();
        reset(WolfSlayerDiagnostics.Signal.DISCONNECT, true);
        health = new Health(Stage.NO_WORLD, Context.UNCONFIRMED, Source.NONE);
    }

    private static void reset(WolfSlayerDiagnostics.Signal reason, boolean stopDebug) {
        if (active) DEBUG.event(reason, System.nanoTime());
        if (stopDebug) DEBUG.stop();
        STATE.reset();
        REPORT.clear();
        TINT.reset();
        P2.reset();
        currentLevel = null;
        server = "";
        active = false;
        refreshPair = false;
        watchingT5 = false;
        checkedNamePacket = false;
        checkedOwnerPacket = false;
        binding = "WAIT_QUEST";
        interval = 4;
    }

    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        if (dispatcher.getRoot().getChild("qcawolf") != null) return;
        dispatcher.register(ClientCommands.literal("qcawolf")
                .then(ClientCommands.literal("status").executes(ctx -> {
                    var config = ConfigManager.get().wolfSlayer;
                    var version = FabricLoader.getInstance().getModContainer("qcloudy_addition")
                            .map(mod -> mod.getMetadata().getVersion().getFriendlyString()).orElse("unknown");
                    ctx.getSource().sendFeedback(ModText.component("wolf.status",
                            version, health.stage(), health.context(), health.source(),
                            config.enabled,
                            config.enabled ? "P1=" + P2.flight().details() + " P2=" + REPORT.status(P2.p2Details()) + " bind="
                                    + (P2.hasBody() ? "BOUND" : binding) : "OFF"));
                    return 1;
                }))
                .then(ClientCommands.literal("debug")
                        .then(ClientCommands.literal("start").executes(ctx -> {
                            long now = System.nanoTime();
                            DEBUG.start(now);
                            DEBUG.readiness(health, now);
                            return reply(ctx.getSource(), "wolf.debug.started", 1);
                        }))
                        .then(ClientCommands.literal("stop").executes(ctx -> {
                            DEBUG.stop();
                            return reply(ctx.getSource(), "wolf.debug.stopped", 1);
                        }))
                        .then(ClientCommands.literal("clear").executes(ctx -> {
                            DEBUG.clear();
                            return reply(ctx.getSource(), "wolf.debug.cleared", 1);
                        }))
                        .then(ClientCommands.literal("export").executes(ctx -> {
                            try {
                                var folder = FabricLoader.getInstance().getConfigDir().resolve("qca-wolf-diagnostics");
                                var path = DEBUG.export(folder);
                                ctx.getSource().sendFeedback(ModText.component("wolf.debug.saved", path.getFileName()));
                                return 1;
                            } catch (IOException e) {
                                return reply(ctx.getSource(), "wolf.debug.error", 0);
                            }
                        })))
                .then(ClientCommands.literal("reset").executes(ctx -> {
                    var config = ConfigManager.get();
                    config.wolfSlayer = new ModConfig.WolfSlayer();
                    ConfigManager.save();
                    reset(WolfSlayerDiagnostics.Signal.CONTEXT, true);
                    return reply(ctx.getSource(), "wolf.reset", 1);
                })));
    }

    private static int reply(FabricClientCommandSource source, String key, int result) {
        source.sendFeedback(ModText.component(key));
        return result;
    }
}
