package cloudy.autume.addition.combat;

import cloudy.autume.addition.tracker.IslandArea;
import net.minecraft.ChatFormatting;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/** Recognize health nameplates by structure. Only the exceptions depend on identity. */
final class MobNameplateRules {
    private static final String HP = "(?:[0-9]{1,12}|[0-9]{1,3}(?:,[0-9]{3}){1,3})(?:\\.[0-9]{1,3})?[kKmMbB]?";
    // Elusive, mythological, pest, shielded, spooky, critter and timid glyphs are special.
    private static final String TYPES = "(?:[\uE070-\uE076\uE078-\uE07D\uE081\uE083-\uE086⚓♃♧] ?){0,3}";
    private static final String LEVEL = "(?:\\[Lv\\.? *(?:[0-9]{1,5}|[0-9]{1,2},[0-9]{3})] *)?";
    private static final String HEALTH = HP + "(?: */ *" + HP + ")? *[❤♥\uE010]";
    // Digits can be part of a name. Circled numbers belong to quest markers.
    private static final Pattern LABEL = Pattern.compile("^" + LEVEL + TYPES
            + "([\\p{L}][\\p{L}\\p{M}0-9 ._'’-]{0,79}?) +" + HEALTH + "$");
    private static final Pattern HEALTH_END = Pattern.compile(" " + HEALTH + "[ ﴿]*$");
    private static final Pattern BAR_PREFIX = Pattern.compile("(?i)^[﴾☠ ]*(?:boss: *)?" + LEVEL + "[\\p{Co}\\p{So} ]*");
    private static final Pattern BAR_SUFFIX = Pattern.compile("(?i)(?: +(?:[:|-] *)?(?:" + HEALTH
            + "|[0-9.]+%))?[ ﴿]*$");
    private static final Pattern FORMAT_MARKS = Pattern.compile("[\u200B\u2060\uFE0E\uFE0F\uFEFF]");
    private static final Pattern SPACES = Pattern.compile("[\\p{Z}\\t]+");
    private static final Pattern NON_WORD = Pattern.compile("[^\\p{L}\\p{M}\\p{N}]+");
    private static final Pattern OBJECTIVE = Pattern.compile(
            "\\b(?:objectives?|quests?|commissions?|tasks?|contracts?|bount(?:y|ies)|targets?|missions?|"
                    + "kill|slay|hunt|defeat|eliminate|exterminate|capture|catch|rescue|find|track|collect|"
                    + "deliver|feed|tame|talk to|interact|escort|protect|bring|slayer|slain|wanted)\\b");
    private static final Pattern MARKER = Pattern.compile(
            "(?i)(?:\\b(?:click|quest|objective|target|boss|elite|npc|interact|right-click|talk to|mini-?boss)\\b"
                    + "|[✯✪★✰✫⚝☠❗❓⚠➊-➓]|^[!?]+$)");

    private static final Pattern DONE = Pattern.compile(
            "(?:[✔✓]|\\b(?:done|completed?|finished)\\b|\\b100(?:\\.0+)?%|\\b([1-9][0-9,]*) */ *\\1\\b)");
    private static final Pattern PROGRESS = Pattern.compile("\\b[0-9,]+ */ *[0-9,]+\\b");
    private static final Pattern OTHER_WIDGET = Pattern.compile(
            "^(?:pet|pets|skills?|party|players|area|profile|stats|effects|equipment|dungeon|server|slayer quest)\\b *:");
    private static final Pattern DIRECTIVE = Pattern.compile(
            "^(?:(?:objective|quest|target|kill|slay|hunt|defeat|eliminate|exterminate|capture|catch|rescue|find|"
                    + "track|feed|tame|protect|the|a|an|any|[0-9]+) +)+");
    // Only expand a generic objective (e.g. 'Kill Zombies') to a family, never a specific one.
    private static final Set<String> FAMILIES = Set.of("zombie", "skeleton", "spider", "wolf", "enderman",
            "creeper", "blaze", "pigman", "slime", "goblin", "witch", "ghast", "silverfish", "guardian");

    private MobNameplateRules() {}

    static String clean(String raw) {
        String text = FORMAT_MARKS.matcher(ChatFormatting.stripFormatting(raw)).replaceAll("");
        return SPACES.matcher(text).replaceAll(" ").strip();
    }

    static String ordinaryName(String raw, IslandArea area) {
        return ordinaryName(raw, area, false);
    }

    static String ordinaryName(String raw, IslandArea area, boolean dungeon) {
        if (raw == null || raw.length() > 256 || raw.indexOf('\n') >= 0 || raw.indexOf('\r') >= 0) return null;
        var match = LABEL.matcher(clean(raw));
        if (!match.matches()) return null;
        String name = match.group(1).replace('’', '\'').toLowerCase(Locale.ROOT);
        if (name.equals("health") || name.equals("hp") || name.equals("max health")) return null;
        return ProtectedMobNames.keep(name, area, dungeon) ? null : name;
    }

    static String bossTitle(String raw) {
        String title = BAR_PREFIX.matcher(clean(raw)).replaceFirst("");
        return BAR_SUFFIX.matcher(title).replaceFirst("").replace('’', '\'').strip().toLowerCase(Locale.ROOT);
    }

    static boolean isMarker(String raw) {
        if (raw == null) return false;
        String line = clean(raw);
        // A complete adjacent elite's nameplate is not a separate marker for this mob.
        return MARKER.matcher(line).find() && !HEALTH_END.matcher(line).find();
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
            if (text.isEmpty() || text.startsWith("⏣") || text.startsWith("\uE067")
                    || OTHER_WIDGET.matcher(text).find()) {
                remaining = 0;
                continue;
            }
            boolean objective = OBJECTIVE.matcher(text).find();
            if ((objective || remaining > 0) && !DONE.matcher(text).find()) {
                String words = NON_WORD.matcher(PROGRESS.matcher(text).replaceAll(" ")).replaceAll(" ").strip();
                if (!words.isEmpty()) targets.add(" " + words + " ");
            }
            if (objective) remaining = text.contains("quest") || text.contains("commission") ? 8 : 2;
            else if (remaining > 0) remaining--;
        }
    }

    static boolean targeted(String name, List<String> objectives) {
        if (objectives.isEmpty()) return false;
        String words = NON_WORD.matcher(name).replaceAll(" ").strip();
        if (mentions(words, objectives, false)) return true;
        int firstSpace = words.indexOf(' ');
        if (firstSpace < 0) return false;
        String first = words.substring(0, firstSpace);
        String last = words.substring(words.lastIndexOf(' ') + 1);
        return (FAMILIES.contains(first) && mentions(first, objectives, true))
                || (FAMILIES.contains(last) && mentions(last, objectives, true));
    }

    private static boolean mentions(String name, List<String> objectives, boolean family) {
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
        for (String line : objectives) {
            if (!line.contains(one) && !line.contains(many)) continue;
            if (!family) return true;
            String target = DIRECTIVE.matcher(line.strip()).replaceFirst("");
            if (target.equals(name) || target.equals(plural) || target.startsWith(name + " slayer")
                    || target.startsWith(plural + " in ") || target.startsWith(plural + " x")) return true;
        }
        return false;
    }
}
