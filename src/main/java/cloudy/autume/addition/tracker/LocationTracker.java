package cloudy.autume.addition.tracker;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public final class LocationTracker {
    private static final Pattern LOCATION_MARKER = Pattern.compile("[\uE067⏣\uE020ф]");
    private static final Pattern PROFILE_LINE = Pattern.compile("(?i)^Profile:\\s*(.+?)\\s*$");
    private static IslandArea area = IslandArea.NONE;
    private static boolean skyBlock;
    private static String visibleLocation = "";
    private static String profileName = "default";
    private static boolean dungeon;
    private static boolean rift;
    private static List<String> receivedScoreboardLines = List.of();

    private LocationTracker() {
    }

    public static void update(Minecraft client) {
        if (client.level == null || client.player == null) {
            clearWorldContext();
            return;
        }

        List<String> lines = scoreboardLines(client);
        receivedScoreboardLines = List.copyOf(lines);
        String serverBrand = client.player.connection == null
                ? "" : client.player.connection.serverBrand();
        String joined = String.join("\n", lines).toLowerCase(Locale.ROOT);
        skyBlock = HypixelSessionTracker.allowsPassiveSkyBlock(serverBrand, lines);
        if (!skyBlock) {
            area = IslandArea.NONE;
            visibleLocation = "";
            dungeon = false;
            rift = false;
            if (HypixelSessionTracker.hasAuthoritativeLocation()) profileName = "default";
            return;
        }

        // Profile labels are not guaranteed to be present in every scoreboard
        // refresh. Keep the last explicit received label until SkyBlock is
        // exited instead of bouncing the persistence key back to "default".
        observeProfile(lines);
        String mode = HypixelSessionTracker.mode().trim().toLowerCase(Locale.ROOT);
        String map = HypixelSessionTracker.map().trim().toLowerCase(Locale.ROOT);
        String apiLocation = mode + "\n" + map;
        dungeon = containsAny(apiLocation, "dungeon", "catacombs")
                || containsAny(joined, "the catacombs", "dungeon cleared", "cleared:");
        rift = containsAny(apiLocation, "the rift", "rift")
                || containsAny(joined, "the rift", "rift time", "wizard tower");

        visibleLocation = lines.stream()
                .filter(line -> LOCATION_MARKER.matcher(line).find())
                .findFirst()
                .orElse("");
        area = resolveArea(mode, map, visibleLocation, joined);
    }

    // The Mod API mode identifies the entire island, even in shared subareas such as
    // Blacksmith and Rock Petting Zoo. Never infer an island from a quest mentioning it.
    static IslandArea resolveArea(String mode, String map, String visible, String joined) {
        IslandArea island = switch (mode) {
            case "hub" -> IslandArea.HUB;
            case "mining_1", "golemforge" -> IslandArea.GOLEMFORGE;
            case "mining_2", "deep_caverns" -> IslandArea.DEEP_CAVERNS;
            case "", "skyblock" -> switch (map) {
                case "hub" -> IslandArea.HUB;
                case "golemforge", "gold mine" -> IslandArea.GOLEMFORGE;
                case "deep caverns" -> IslandArea.DEEP_CAVERNS;
                default -> IslandArea.NONE;
            };
            default -> IslandArea.NONE;
        };
        if (island != IslandArea.NONE) return island;

        boolean pending = (mode.isEmpty() || mode.equals("skyblock")) && map.isEmpty();
        if (pending && !visible.isEmpty() && !containsAny(joined, "rift time", "the rift",
                "dungeon cleared", "the catacombs", "dungeon hub")) {
            island = classifyEvidence(visible);
        } else {
            island = classifyRegionalEvidence(visible.isEmpty() ? joined : visible);
        }
        if (island == IslandArea.NONE && (!mode.isEmpty() || !map.isEmpty())) {
            island = classifyRegionalEvidence(mode + "\n" + map);
        }
        if (island == IslandArea.NONE && !visible.isEmpty()) island = classifyRegionalEvidence(joined);
        return island;
    }

    static IslandArea classifyEvidence(String evidence) {
        // Match a complete Overworld location row. In particular, "Dungeon Hub",
        // "Dwarven Village", and the Rift's mirrored locations are distinct.
        String row = evidence.strip().toLowerCase(Locale.ROOT);
        if (row.startsWith("⏣") || row.startsWith("\uE067")) {
            switch (row.substring(1).strip().replace('’', '\'')) {
                case "hub", "village", "auction house", "bazaar", "community center",
                        "coal mine", "graveyard", "forest", "ruins", "mountain", "wilderness",
                        "colosseum", "farm", "fishing outpost", "fisherman's hut", "fashion shop",
                        "rabbit house", "abiphones & co.", "shen's auction", "thaumaturgist",
                        "mining district", "foraging camp", "catacombs entrance", "flower house" -> {
                    return IslandArea.HUB;
                }
                case "golemforge", "copper mine", "iron mine", "gold mine", "golemheart mine",
                        "golemforge bank", "poppy garden", "rusty's closet", "pickaxes 'n more",
                        "cole's home", "the mint" -> {
                    return IslandArea.GOLEMFORGE;
                }
                case "deep caverns", "lapis quarry", "cult library", "cult baths",
                        "enchanted cultgrounds", "redstone caverns", "piglin's den", "piglin's den bank",
                        "slimehill", "slimehold", "diamond reserve" -> {
                    return IslandArea.DEEP_CAVERNS;
                }
            }
        }
        return classifyRegionalEvidence(evidence);
    }

    private static IslandArea classifyRegionalEvidence(String evidence) {
        evidence = evidence.toLowerCase(Locale.ROOT);
        if (evidence.contains("critter safari entrance")) {
            return IslandArea.TORRHUS_CANYON;
        } else if (containsAny(evidence, "critter safari", "safari zone", "cavern biome", "forest biome",
                "haunted biome", "icy biome")) {
            return IslandArea.CRITTER_SAFARI;
        } else if (containsAny(evidence, "galatea", "agatha's contest", "agathas contest",
                "hina chapter", "hina's chapter", "hinas chapter")) {
            return IslandArea.GALATEA;
        } else if (containsAny(evidence, "moonglade marsh")) {
            return IslandArea.MOONGLADE_MARSH;
        } else if (containsAny(evidence, "backwater bayou")) {
            return IslandArea.BACKWATER_BAYOU;
        } else if (containsAny(evidence, "lotus atoll")) {
            return IslandArea.LOTUS_ATOLL;
        } else if (containsAny(evidence, "spider's den", "spiders den")) {
            return IslandArea.SPIDERS_DEN;
        } else if (containsAny(evidence, "jerry's workshop", "jerrys workshop", "jerry island")) {
            return IslandArea.JERRYS_WORKSHOP;
        } else if (isExactLocation(evidence, "the garden") || isExactLocation(evidence, "garden")) {
            return IslandArea.GARDEN;
        } else if (containsAny(evidence, "torrhus canyon", "torrhus heights", "miria's hut",
                "pangolin hideaway", "spring path", "torrhus springs", "spring shallows",
                "spring depths", "ant's cave", "hotspot haven", "desert temple",
                "critter safari entrance", "helia", "miria's contest", "mirias contest",
                "the benefactor")) {
            return IslandArea.TORRHUS_CANYON;
        } else if (containsAny(evidence, "glacite tunnels", "dwarven base camp", "great glacite lake",
                "fossil research center", "grandpa wolf's cave")) {
            return IslandArea.GLACITE_TUNNELS;
        } else if (containsAny(evidence, "glacite mineshaft", "mineshaft")) {
            return IslandArea.MINESHAFT;
        } else if (containsAny(evidence, "crystal hollows", "crystal nucleus", "mithril deposits",
                "mines of divan", "goblin holdout", "goblin queen's den", "precursor remnants",
                "lost precursor city", "magma fields", "khazad-dûm", "khazad-dum", "fairy grotto",
                "jungle temple", "dragon's lair") || isExactLocation(evidence, "jungle")) {
            return IslandArea.CRYSTAL_HOLLOWS;
        } else if (containsAny(evidence, "dwarven mines", "dwarven village", "dwarven base camp",
                "the forge", "forge basin", "palace bridge", "royal palace", "aristocrat passage",
                "hanging court", "divan's gateway", "far reserve", "goblin burrows", "miner's guild",
                "great ice wall", "the mist", "abandoned quarry", "grand library", "barracks of heroes",
                "the lift", "royal quarters", "lava springs", "cliffside veins", "rampart's quarry",
                "upper mines", "royal mines", "dwarven tavern", "c&c minecarts co.",
                "gates to the mines", "ironman's guild")) {
            return IslandArea.DWARVEN_MINES;
        } else if (containsAny(evidence, "crimson isle", "stronghold", "crimson fields", "blazing volcano",
                "odger's hut", "plhlegblast pool", "magma chamber", "aura's lab", "matriarch's lair",
                "belly of the beast", "dojo", "burning desert", "mystic marsh", "barbarian outpost",
                "mage outpost", "dragontail", "chief's hut", "the dukedom", "the bastion", "scarleton",
                "throne room", "mage council", "igrupan's house", "igrupan's chicken coop", "cathedral",
                "courtyard", "the wasteland", "ruins of ashfang", "forgotten skull", "smoldering tomb")) {
            return IslandArea.CRIMSON_ISLE;
        } else if (containsAny(evidence, "the end", "dragon's nest", "void sepulture", "zealot bruiser hideout")) {
            return IslandArea.THE_END;
        }
        return IslandArea.NONE;
    }

    public static IslandArea area() {
        return area;
    }

    public static boolean isSkyBlock() {
        return skyBlock || HypixelSessionTracker.isSkyBlockConfirmed();
    }

    public static String visibleLocation() {
        return visibleLocation;
    }

    public static String profileName() {
        return profileName;
    }

    /** Updates the profile only from an explicit received Profile line. */
    public static void observeProfile(Iterable<String> receivedLines) {
        if (!isSkyBlock()) return;
        for (String raw : receivedLines) {
            var matcher = PROFILE_LINE.matcher(strip(raw).trim());
            if (!matcher.matches()) continue;
            String observed = matcher.group(1).trim();
            if (!observed.isEmpty()) {
                PetTracker.observeProfile(observed);
                profileName = observed;
            }
            return;
        }
    }

    public static boolean isDungeon() {
        return dungeon;
    }

    public static boolean isRift() {
        return rift;
    }

    /** Scoreboard text already received by the vanilla client, stripped of formatting. */
    public static List<String> scoreboardLines() {
        return receivedScoreboardLines;
    }

    /** Reads the currently displayed scoreboard immediately instead of waiting for the periodic tracker tick. */
    public static List<String> liveScoreboardLines(Minecraft client) {
        if (client == null || client.level == null) return List.of();
        return List.copyOf(scoreboardLines(client));
    }

    public static List<String> liveSlayerRows(Minecraft client) {
        if (client == null || client.level == null || client.player == null) return List.of();
        return SidebarScoreboardReader.questRows(client.level.getScoreboard(), client.player.getScoreboardName());
    }

    public static void reset() {
        area = IslandArea.NONE;
        skyBlock = false;
        visibleLocation = "";
        profileName = "default";
        dungeon = false;
        rift = false;
        receivedScoreboardLines = List.of();
    }

    public static void clearWorldContext() {
        area = IslandArea.NONE;
        skyBlock = false;
        visibleLocation = "";
        dungeon = false;
        rift = false;
        receivedScoreboardLines = List.of();
    }

    private static boolean containsAny(String evidence, String... needles) {
        for (String needle : needles) if (evidence.contains(needle)) return true;
        return false;
    }

    /**
     * Some SkyBlock subareas share a word with a different island. In particular,
     * Crystal Hollows has an exact "Jungle" subarea while The Park reports
     * "Jungle Island". Substring matching would incorrectly enable mining HUDs in
     * The Park, so ambiguous short names must match the complete received location.
     */
    private static boolean isExactLocation(String evidence, String expected) {
        String location = LOCATION_MARKER.matcher(evidence).replaceAll("").trim();
        return location.equals(expected);
    }

    private static List<String> scoreboardLines(Minecraft client) {
        return SidebarScoreboardReader.read(client.level.getScoreboard(),
                client.player == null ? null : client.player.getScoreboardName());
    }

    private static String strip(String text) {
        String stripped = ChatFormatting.stripFormatting(text);
        return stripped == null ? "" : stripped;
    }
}
