package cloudy.autume.addition.slayer;

import net.minecraft.ChatFormatting;
import net.minecraft.world.phys.Vec3;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.regex.Pattern;

/** Strict parsers for public, already displayed Slayer quest/nametag text. */
final class WolfSlayerEvidence {
    private static final String NUMBER = "(?:[0-9]{1,9}|[0-9]{1,3}(?:,[0-9]{3}){1,2})(?:\\.[0-9]{1,3})?[kKmMbB]?";
    private static final String TIER_TEXT = "(?:Tier +)?(I|II|III|IV|V|[1-5])";
    private static final Pattern QUEST = Pattern.compile("(Sven Packmaster|Packmaster Soul)(?: +" + TIER_TEXT + ")?",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern OTHER_QUEST = Pattern.compile(
            "(?:Revenant Horror|Atoned Horror|Tarantula Broodfather|Conjoined Brood|Voidgloom Seraph|"
                    + "Inferno Demonlord|Riftstalker Bloodfiend|Bloodfiend)(?: +" + TIER_TEXT + ")?",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern BOSS_TIER = Pattern.compile("^" + TIER_TEXT + "(?: +|$)", Pattern.CASE_INSENSITIVE);
    private static final Pattern LEVEL = Pattern.compile("^\\[Lv\\.? *[0-9]{1,4}\\] *", Pattern.CASE_INSENSITIVE);
    private static final Pattern FORMAT_MARKS = Pattern.compile("[\\p{Cf}\\uFE0E\\uFE0F]");
    private static final Pattern OWNER_SUFFIX = Pattern.compile("[\\p{So}\\p{Co} ]+$");
    private static final Pattern FIGHT = Pattern.compile(
            "^Slay the boss!? *(?:\\([0-9]{1,2}:[0-5][0-9]\\)|[0-9]{1,2}:[0-5][0-9])?$",
            Pattern.CASE_INSENSITIVE);
    private static final String PAIR = "(" + NUMBER + ")\\s*/\\s*(" + NUMBER + ")";
    private static final Pattern XP = Pattern.compile("(?:\\(" + PAIR + "\\)|" + PAIR + ") Combat XP");
    private static final Pattern KILLS = Pattern.compile("([0-9]{1,9}) */ *([0-9]{1,9}) Kills?", Pattern.CASE_INSENSITIVE);
    private static final Pattern SPACES = Pattern.compile("[\\p{Z}\\s]+");
    private static final Pattern SIDEBAR_DECORATION = Pattern.compile("[\\p{Cf}\\p{Co}\\p{So}\\p{Mn}]+");
    private static final Pattern MOB_ICONS = Pattern.compile("^[\\p{So}\\p{Co}\\p{Cf}\\p{Mn}\\p{Sk}\\p{Sm} ]+");
    private static final Pattern PERCENT = Pattern.compile("([0-9]{1,3}(?:\\.[0-9]{1,3})?)%");
    private static final Pattern OWNER = Pattern.compile("([a-zA-Z0-9_]{1,16})['’]s? SLAYER BOSS");
    static final String SUMMON_NAMES = "(?:Warrior Wolf|Ranger Wolf|Howling Wolf|Explosive Wolf|Sven Pup|Alpha Pup|Alpha Chief)";
    private static final Pattern SUMMON_TAG = Pattern.compile(SUMMON_NAMES + "(?: (.*))?", Pattern.CASE_INSENSITIVE);
    private static final Pattern BODY_TAG = Pattern.compile("(?:Sven Packmaster|Packmaster Sven|Packmaster Soul)(?: (.*))?",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern STATUS = Pattern.compile("(?:stunned|dead|vulnerable|immune)!?(?: \\([0-9.]+s\\))?",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern HEALTH = Pattern.compile("(" + NUMBER + ")(?:\\s*/\\s*(" + NUMBER + "))?\\s*[❤♥\uE010][\\p{So}\\p{Co} ]*");

    enum Phase { QUEST_ACTIVE, SPAWNING, BOSS_DETECTED, BOSS_ACTIVE, COCOONED, COMPLETED, FAILED, UNKNOWN }
    enum Variant { SVEN_RULES_UNKNOWN, PACKMASTER_SOUL, UNKNOWN }
    enum Confidence { CONFIRMED, ESTIMATED, UNKNOWN, STALE }
    enum Source { SIDEBAR, TAB, NONE }

    record Quest(String name, String tier, Variant variant) {}
    record Progress(double current, double goal, double ratio, Confidence confidence) {}
    record Sidebar(Quest quest, Phase phase, Progress progress) {}
    record BossLabel(String name, String tier, String health, String max) {}
    record Mark(UUID identity, double x, double y, double z, String owner, BossLabel label, boolean visible,
                Vec3 destination) {
        Mark(UUID identity, double x, double y, double z, String owner, BossLabel label, boolean visible) {
            this(identity, x, y, z, owner, label, visible, new Vec3(x, y, z));
        }
    }
    record Boss(UUID labelId, UUID ownerId) {}
    record Reading(Sidebar wolf, Source source, boolean otherQuest) {
        Reading(Sidebar wolf, Source source) { this(wolf, source, false); }
    }
    private record Section(Sidebar wolf, boolean explicitOther, boolean ambiguous) {
        Section(Sidebar wolf, boolean explicitOther) { this(wolf, explicitOther, false); }
    }

    static Sidebar sidebar(List<String> lines) {
        return section(lines, false).wolf();
    }

    static Reading selectQuest(List<String> sidebar, Supplier<List<String>> tab) {
        return selectQuest(sidebar, tab, false);
    }

    static Reading selectQuest(List<String> sidebar, Supplier<List<String>> tab, boolean cocoon) {
        Section primary = section(sidebar, false);
        if (primary.ambiguous()) return new Reading(null, Source.NONE);
        if (primary.explicitOther()) return new Reading(null, Source.NONE, true);
        Sidebar wolf = primary.wolf();
        if (wolf != null && (cocoon || wolf.phase() != Phase.QUEST_ACTIVE)) return new Reading(wolf, Source.SIDEBAR);
        Section secondary = section(tab.get(), true);
        Sidebar alternate = secondary.wolf();
        // A stale Tab kill count during the egg animation is not a normal restart.
        if (cocoon && alternate != null && alternate.phase() == Phase.SPAWNING) return new Reading(null, Source.NONE);
        if (alternate != null && (wolf == null
                || wolf.quest().equals(alternate.quest()) && alternate.phase() != Phase.QUEST_ACTIVE)) {
            return new Reading(alternate, Source.TAB);
        }
        return new Reading(wolf, wolf == null ? Source.NONE : Source.SIDEBAR, wolf == null && secondary.explicitOther());
    }

    private static String questText(String value) {
        String plain = SIDEBAR_DECORATION.matcher(clean(value)).replaceAll("");
        return SPACES.matcher(plain).replaceAll(" ").strip();
    }

    private static Section section(List<String> lines, boolean tab) {
        int header = -1;
        for (int i = 0; i < lines.size(); i++) {
            String row = questText(lines.get(i));
            if (!(row.equalsIgnoreCase("Slayer Quest") || row.equalsIgnoreCase("Slayer Quest:")
                    || tab && row.equalsIgnoreCase("Slayer:"))) continue;
            if (header >= 0) return new Section(null, false, true);
            header = i;
        }
        if (header < 0) return new Section(null, false);
        int nameIndex = nextNonEmpty(lines, header + 1);
        if (nameIndex < 0) return new Section(null, false);
        String name = questText(lines.get(nameIndex));
        if (OTHER_QUEST.matcher(name).matches()) return new Section(null, true);
        var matcher = QUEST.matcher(name);
        if (!matcher.matches()) return new Section(null, false);
        Quest quest = quest(matcher.group(1), matcher.group(2));
        if (quest == null) return new Section(null, false);
        int statusIndex = nextNonEmpty(lines, nameIndex + 1);
        String status = statusIndex < 0 ? "" : questText(lines.get(statusIndex));
        if (status.equalsIgnoreCase("Boss slain!")) return new Section(new Sidebar(quest, Phase.COMPLETED, null), false);
        if (FIGHT.matcher(status).matches()) return new Section(new Sidebar(quest, Phase.BOSS_DETECTED, null), false);
        Progress p = progress(status);
        return new Section(new Sidebar(quest, p == null ? Phase.QUEST_ACTIVE : Phase.SPAWNING, p), false);
    }

    private static int nextNonEmpty(List<String> lines, int start) {
        for (int i = start; i < Math.min(lines.size(), start + 3); i++) {
            if (!questText(lines.get(i)).isEmpty()) return i;
        }
        return -1;
    }

    private static Quest quest(String name, String rawTier) {
        String tier = normalizeTier(rawTier);
        boolean soul = name.equalsIgnoreCase("Packmaster Soul");
        if (soul) {
            if (!tier.isEmpty() && !tier.equals("V")) return null;
            return new Quest("Packmaster Soul", "V", Variant.PACKMASTER_SOUL);
        }
        if (tier.isEmpty()) return null;
        if (tier.equals("V")) return new Quest("Packmaster Soul", tier, Variant.PACKMASTER_SOUL);
        return new Quest("Sven Packmaster", tier, Variant.SVEN_RULES_UNKNOWN);
    }

    private static String normalizeTier(String raw) {
        if (raw == null) return "";
        return switch (raw) {
            case "1" -> "I";
            case "2" -> "II";
            case "3" -> "III";
            case "4" -> "IV";
            case "5" -> "V";
            default -> raw.toUpperCase(Locale.ROOT);
        };
    }

    private static Progress progress(String line) {
        var kills = KILLS.matcher(line);
        if (kills.matches()) {
            int current = Integer.parseInt(kills.group(1));
            int goal = Integer.parseInt(kills.group(2));
            if (goal <= 0 || current > goal) return null;
            return new Progress(current, goal, (double) current / goal, Confidence.CONFIRMED);
        }
        var m = XP.matcher(line);
        if (m.matches()) {
            String a = m.group(1) != null ? m.group(1) : m.group(3);
            String b = m.group(2) != null ? m.group(2) : m.group(4);
            double current = number(a);
            double goal = number(b);
            if (current < 0 || goal <= 0 || current > goal) return null;
            boolean approximate = hasSuffix(a) || hasSuffix(b) || a.contains(".") || b.contains(".");
            return new Progress(current, goal, current / goal,
                    approximate ? Confidence.ESTIMATED : Confidence.CONFIRMED);
        }
        m = PERCENT.matcher(line);
        if (!m.matches()) return null;
        double pct = Double.parseDouble(m.group(1));
        return pct <= 100 ? new Progress(-1, -1, pct / 100.0, Confidence.CONFIRMED) : null;
    }

    static String owner(String text) {
        // Keep the complete player token. Decorations may surround the line, never match substrings.
        String line = MOB_ICONS.matcher(plainLabel(text)).replaceFirst("");
        var m = OWNER.matcher(OWNER_SUFFIX.matcher(line).replaceFirst(""));
        return m.matches() ? m.group(1) : null;
    }

    private static String plainLabel(String text) {
        return SPACES.matcher(FORMAT_MARKS.matcher(clean(text)).replaceAll("")).replaceAll(" ").strip();
    }

    /** Discard only leading level/type icons. The trailing public heart is part of the HP grammar. */
    static String mobText(String text) {
        String line = plainLabel(text);
        line = MOB_ICONS.matcher(line).replaceFirst("");
        line = LEVEL.matcher(line).replaceFirst("");
        return MOB_ICONS.matcher(line).replaceFirst("");
    }

    enum Tag { BODY, SUMMON, OWNER, OTHER_BOSS, OTHER }

    // Display classification also accepts zero HP and disabled wolves. Neither is
    // sufficient evidence for the encounter tracker to select a live target.
    static Tag tag(String text) {
        String line = mobText(text);
        var summon = SUMMON_TAG.matcher(line);
        if (summon.matches() && tagSuffix(summon.group(1))) return Tag.SUMMON;
        var body = BODY_TAG.matcher(line);
        if (body.matches() && (body.group(1) == null || tagSuffix(body.group(1))
                || tagSuffix(BOSS_TIER.matcher(body.group(1)).replaceFirst("")))) return Tag.BODY;
        if (line.contains("SLAYER BOSS") && owner(text) != null) return Tag.OWNER;
        return OTHER_QUEST.matcher(line).lookingAt() ? Tag.OTHER_BOSS : Tag.OTHER;
    }

    private static boolean tagSuffix(String suffix) {
        if (suffix == null || suffix.isEmpty()) return true;
        String rest = MOB_ICONS.matcher(suffix).replaceFirst("");
        var hp = HEALTH.matcher(rest);
        if (hp.lookingAt()) rest = rest.substring(hp.end()).strip();
        return rest.isEmpty() || STATUS.matcher(rest).matches();
    }

    static BossLabel bossLabel(String text) {
        String line = mobText(text);
        for (String boss : List.of("Sven Packmaster", "Packmaster Soul")) {
            if (!(line.equals(boss) || line.startsWith(boss + " "))) continue;
            String suffix = line.substring(boss.length()).strip();
            String tier = "";
            var tierMatch = BOSS_TIER.matcher(suffix);
            if (tierMatch.find() && !HEALTH.matcher(suffix).matches()) {
                tier = normalizeTier(tierMatch.group(1));
                suffix = suffix.substring(tierMatch.end()).strip();
            }
            String identity = boss.equals("Sven Packmaster") && tier.equals("V") ? "Packmaster Soul" : boss;
            if (suffix.isEmpty()) return new BossLabel(identity, tier, null, null);
            suffix = MOB_ICONS.matcher(suffix).replaceFirst("");
            var hp = HEALTH.matcher(suffix);
            if (!hp.matches() || number(hp.group(1)) <= 0) return null;
            if (hp.group(2) != null && (number(hp.group(2)) <= 0 || number(hp.group(1)) > number(hp.group(2)))) {
                return null;
            }
            return new BossLabel(identity, tier, hp.group(1), hp.group(2));
        }
        return null;
    }

    /** Chiefs carry their own owner stands. Match a visible pair, never a player-wide count. */
    static Boss resolveBoss(Quest quest, String localName, List<Mark> marks) {
        if (localName == null || localName.isBlank()) return null;
        Boss found = null;
        for (Mark name : marks) {
            if (name.label() == null) continue;
            Mark local = null;
            boolean foreign = false;
            for (Mark owner : marks) {
                if (owner.owner() == null || !sameStack(owner, name)) continue;
                if (!localName.equalsIgnoreCase(owner.owner())) {
                    foreign = true;
                } else if (owner.visible() && local == null) {
                    local = owner;
                }
            }
            if (local == null) continue;
            BossLabel label = name.label();
            if (foreign || found != null || !name.visible() || !quest.name().equals(label.name())
                    || !label.tier().isEmpty() && !quest.tier().equals(label.tier())) return null;
            found = new Boss(name.identity(), local.identity());
        }
        return found;
    }

    /** Reject foreign or ambiguous Chief stacks, even if another boss is out of view. */
    static boolean eligibleChief(String localName, List<Mark> marks, double x, double y, double z,
                                 boolean requireLocal) {
        return eligibleChief(localName, marks, x, y, z, new Vec3(x, y, z), requireLocal);
    }

    static boolean eligibleChief(String localName, List<Mark> marks, double x, double y, double z,
                                 Vec3 destination, boolean requireLocal) {
        boolean own = false;
        for (Mark mark : marks) {
            if (mark.owner() == null || !sameStack(mark, x, y, z, destination)) continue;
            if (!localName.equalsIgnoreCase(mark.owner())) return false;
            own |= mark.visible();
        }
        return own || !requireLocal;
    }

    static boolean sameStack(Mark a, Mark b) {
        return sameStack(a, b.x(), b.y(), b.z(), b.destination());
    }

    static boolean sameStack(Mark a, double x, double y, double z, Vec3 destination) {
        // Never compare one stand's current position with the other stand's destination.
        // Foreign owners at either alignment must still veto a match.
        Vec3 to = a.destination();
        return Math.abs(a.y() - y) <= 1.25 && Math.hypot(a.x() - x, a.z() - z) <= .25
                || Math.abs(to.y - destination.y) <= 1.25 && Math.hypot(to.x - destination.x, to.z - destination.z) <= .25;
    }

    static String clean(String value) {
        if (value == null || value.length() > 512) return "";
        String stripped = ChatFormatting.stripFormatting(value);
        return stripped == null || stripped.length() > 180 ? "" : stripped.replace('\u00a0', ' ').strip();
    }

    private static boolean hasSuffix(String value) {
        return !value.isEmpty() && Character.isLetter(value.charAt(value.length() - 1));
    }

    static double number(String raw) {
        String value = raw.replace(",", "").toLowerCase(Locale.ROOT);
        int scale = switch (value.charAt(value.length() - 1)) {
            case 'k' -> 3;
            case 'm' -> 6;
            case 'b' -> 9;
            default -> 0;
        };
        if (scale != 0) value = value.substring(0, value.length() - 1);
        try {
            return new BigDecimal(value).movePointRight(scale).doubleValue();
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }
}
