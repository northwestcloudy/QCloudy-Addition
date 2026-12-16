package cloudy.autume.addition.combat;

import cloudy.autume.addition.tracker.IslandArea;
import net.minecraft.ChatFormatting;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/** Only complete names of repeatable mobs are candidates. Unknown names and markers stay visible. */
final class MobNameplateRules {
    private static final String HP = "(?:[0-9]{1,12}|[0-9]{1,3}(?:,[0-9]{3}){1,3})(?:\\.[0-9]{1,3})?[kKmMbB]?";
    // Only allow type glyphs seen on regular mobs, in the prefix position. Other glyphs in
    // the same font can identify special encounters, pests or critters. Never trim all symbols.
    private static final String TYPES = "(?:[\uE070-\uE076\uE078\uE07A-\uE07D\uE081\uE083-\uE085⚓♃♧] ?){0,3}";
    private static final Pattern LABEL = Pattern.compile(
            "^(?:\\[Lv\\.? *[0-9]{1,4}] *)?" + TYPES + "([a-zA-Z][a-zA-Z '-]{0,50}?) +"
                    + HP + "(?: */ *" + HP + ")? *[❤♥\uE010]$");
    private static final Pattern FORMAT_MARKS = Pattern.compile("[\u200B\u2060\uFE0E\uFE0F\uFEFF]");
    private static final Pattern SPACES = Pattern.compile("[\\p{Z}\\t]+");
    private static final Pattern NON_WORD = Pattern.compile("[^a-z0-9]+");
    private static final Pattern OBJECTIVE = Pattern.compile(
            "\\b(?:objectives?|quests?|commissions?|tasks?|contracts?|bount(?:y|ies)|targets?|missions?|"
                    + "kill|slay|hunt|defeat|eliminate|exterminate|capture|catch|rescue|find|track|collect|"
                    + "deliver|feed|tame|talk to|interact|escort|protect|bring|slayer|slain|wanted)\\b");
    private static final Pattern MARKER = Pattern.compile(
            "(?i)(?:\\b(?:click|quest|objective|target|boss|elite|npc|interact|right-click|talk to|mini-?boss)\\b"
                    + "|[✯✪★✰✫⚝☠❗❓⚠➊-➓]|^[!?]+$)");

    // Keep this positive list exact. A star, special modifier, prefix or different name is significant.
    private static final Set<String> ORDINARY = Set.of(
        "zombie", "graveyard zombie", "zombie villager", "skeleton", "spider", "cave spider", "creeper",
        "enderman", "witch", "slime", "silverfish", "drowned", "husk", "stray", "wolf", "zombie pigman",
        "zombified piglin", "pigman", "piglin", "blaze", "ghast", "magma cube", "wither skeleton", "bat",
        "chicken", "pig", "cow", "sheep", "rabbit", "squid", "mooshroom", "mushroom cow", "horse", "ocelot",
        "guardian", "endermite", "crypt ghoul", "old wolf", "pack spirit", "howling spirit", "dasher spider",
        "splitter spider", "spider jockey", "weaver spider", "voracious spider", "spiderling", "gravel skeleton",
        "sneaky creeper", "lapis zombie", "redstone pigman", "emerald slime", "miner zombie", "miner skeleton",
        "diamond zombie", "diamond skeleton", "obsidian defender", "zealot", "zealot bruiser", "watcher",
        "voidling fanatic", "voidling extremist", "ice walker", "treasure hoarder", "goblin", "fireslinger",
        "knifethrower", "weakling", "murderlover", "pitfighter", "ghost", "automaton", "sludge",
        "team treasurite grunt", "yog", "thyst", "flaming spider", "wither spectre", "flare", "smoldering blaze",
        "bezal", "mushroom bull", "mutated blaze", "magma cube rider", "magma glare", "magma slug",
        "barbarian guard", "mage guard", "barbarian", "fire mage", "fireproof witch", "sea walker",
        "sea guardian", "sea witch", "sea archer", "sea leech", "sea zombie", "sea spider", "catfish",
        "night squid", "oasis rabbit", "oasis sheep", "moogma", "lava flame", "lava leech", "fire eel",
        "pyroclastic worm", "crypt lurker", "crypt dreadlord", "crypt soulstealer", "crypt tank zombie",
        "tank zombie", "zombie grunt", "zombie soldier", "zombie knight", "heavy zombie", "super heavy zombie",
        "skeleton grunt", "skeleton soldier", "skeleton master", "skeleton lord", "zombie commander",
        "zombie lord", "skeletor", "skeletor prime", "super archer", "sniper", "crypt undead", "cellar spider",
        "lonely spider", "fels", "wither miner", "wither husk", "splitter spider silverfish", "rain slime",
        "wither guard", "goblin fireslinger", "goblin knifethrower", "fel", "terracotta", "crypt souleater",
        "goblin pitfighter", "glacite walker", "glacite skeleton", "glacite zombie", "pig zombie",
        "charged creeper", "mooshroom cow", "flint skeleton", "nest endermite", "creeperlobber",
        "goblin flamethrower", "glacite bowman", "glacite caver", "glacite mage", "glacite mutt",
        "super tank zombie", "withermancer");

    private MobNameplateRules() {}

    static String clean(String raw) {
        String text = FORMAT_MARKS.matcher(ChatFormatting.stripFormatting(raw)).replaceAll("");
        return SPACES.matcher(text).replaceAll(" ").strip();
    }

    static String ordinaryName(String raw, IslandArea area) {
        if (raw == null || raw.length() > 256 || raw.indexOf('\n') >= 0 || raw.indexOf('\r') >= 0) return null;
        var match = LABEL.matcher(clean(raw));
        if (!match.matches()) return null;
        String name = match.group(1).toLowerCase(Locale.ROOT);
        if (!ORDINARY.contains(name)) return null;
        // Keep ambiguous quest names while the island is still resolving, too.
        if ((area == IslandArea.CRIMSON_ISLE || area == IslandArea.NONE)
                && (name.equals("blaze") || name.equals("wither guard"))) return null;
        if (name.equals("watcher") && area != IslandArea.THE_END) return null;
        return name;
    }

    static boolean isMarker(String raw) {
        return raw != null && MARKER.matcher(clean(raw)).find();
    }

    static List<String> objectives(List<String> sidebar, List<String> tab) {
        var targets = new ArrayList<String>();
        addObjectives(sidebar, targets);
        addObjectives(tab, targets);
        return List.copyOf(targets);
    }

    private static void addObjectives(List<String> lines, List<String> targets) {
        int remaining = 0;
        for (String raw : lines) {
            String text = clean(raw).toLowerCase(Locale.ROOT);
            if (text.isEmpty()) {
                remaining = 0;
                continue;
            }
            boolean objective = OBJECTIVE.matcher(text).find();
            if (objective || remaining > 0) targets.add(" " + NON_WORD.matcher(text).replaceAll(" ") + " ");
            if (objective) remaining = text.contains("quest") || text.contains("commission") ? 8 : 2;
            else if (remaining > 0) remaining--;
        }
    }

    static boolean targeted(String name, List<String> objectives) {
        if (objectives.isEmpty()) return false;
        if (mentions(name, objectives)) return true;
        // A family objective such as "Kill Zombies" also applies to Lapis Zombies and Zombie Knights.
        int firstSpace = name.indexOf(' ');
        if (firstSpace < 0) return false;
        String first = name.substring(0, firstSpace);
        String last = name.substring(name.lastIndexOf(' ') + 1);
        return (ORDINARY.contains(first) && mentions(first, objectives)) || mentions(last, objectives);
    }

    private static boolean mentions(String name, List<String> objectives) {
        int split = name.lastIndexOf(' ') + 1;
        String noun = name.substring(split);
        String plural = name.substring(0, split) + switch (noun) {
            case "wolf" -> "wolves";
            case "enderman" -> "endermen";
            case "pigman" -> "pigmen";
            case "witch" -> "witches";
            case "silverfish", "sheep", "catfish" -> noun;
            default -> noun + "s";
        };
        String one = " " + name + " ";
        String many = " " + plural + " ";
        for (String line : objectives) if (line.contains(one) || line.contains(many)) return true;
        return false;
    }
}
