package cloudy.autume.addition.combat;

import cloudy.autume.addition.hunting.HuntingTextParser;
import cloudy.autume.addition.tracker.IslandArea;

import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** Exceptions for encounters that can display the same plain health line as a regular mob. */
final class ProtectedMobNames {
    private static final Set<String> ENCOUNTERS = Set.of(
            // Slayer bosses, minibosses and named summons. Wolf labels have a separate setting.
            "revenant horror", "atoned horror", "tarantula broodfather", "conjoined brood",
            "sven packmaster", "packmaster sven", "packmaster soul", "voidgloom seraph",
            "inferno demonlord", "riftstalker bloodfiend", "bloodfiend",
            "revenant sycophant", "revenant champion", "deformed revenant", "atoned champion",
            "atoned revenant", "tarantula vermin", "tarantula beast", "mutant tarantula",
            "primordial jockey", "primordial viscount", "pack enforcer", "sven follower", "sven alpha",
            "voidling devotee", "voidling radical", "voidcrazed maniac", "flare demon", "kindleheart demon",
            "burningsoul demon", "warrior wolf", "ranger wolf", "howling wolf", "explosive wolf",
            "sven pup", "alpha pup", "alpha chief", "quazii", "typhoeus",
            // Dungeons, including Watcher variants, floor mechanics and the Wither King.
            "the watcher", "watchful eye", "bonzo", "scarf", "the professor", "professor", "thorn",
            "sadan", "maxor", "storm", "goldor", "necron", "the wither king", "wither king", "kaeman",
            "shadow assassin", "angry archaeologist", "angry archeologist", "lost adventurer",
            "frozen adventurer", "king midas", "midas", "redstone warrior", "shadow warrior",
            "spirit bear", "spirit bow", "spirit bat", "spirit chicken", "spirit rabbit", "spirit wolf",
            "spirit bull", "spirit sheep", "spirit cow", "spirit pig", "sleeping golem", "woke golem",
            "diamond giant", "the diamond giant", "jolly pink giant", "bigfoot", "l.a.s.r.", "lasr",
            "mutant giant", "chaos guardian", "reinforced guardian", "healthy guardian", "laser guardian",
            "undead priest", "undead warrior", "undead mage", "undead archer", "mimic", "prince",
            // World bosses, named objectives and rare encounters.
            "ashfang", "bladesoul", "barbarian duke x", "barbarian duke", "mage outlaw", "kuudra",
            "vanquisher", "kada knight", "matcho", "chickzilla", "millennia-aged blaze", "millennia aged blaze",
            "arachne", "arachne's keeper", "arachne's brood", "broodmother", "bal", "corleone",
            "end stone protector", "endstone protector", "headless horseman", "bacte", "bacte tentacle",
            "leech supreme", "sun gecko", "littlefoot", "key guardian", "golden ghoul", "special zealot",
            "soul of the alpha", "scatha", "powder ghast", "star sentry", "superprotectron", "stoneworm",
            "executive sebastian", "executive wendy", "executive viper", "diamond goblin", "golden goblin",
            "scared skeleton", "beeheemoth", "water snake", "blue jay", "goldolot", "dustybit", "hideonsun",
            "field mouse", "flipflopper", "grizzly bear", "queen ant", "seashine", "zombuddy",
            // Event mobs and elusive sea creatures, also when the type glyph is absent.
            "crazy witch", "cretan bull", "gaia construct", "harpy", "king minos", "manticore",
            "minos champion", "minos hunter", "minos inquisitor", "minotaur", "phantom spirit", "scary jerry",
            "siamese lynxes", "sphinx", "stranded nymph", "trick or treater", "wither gourd", "wraith",
            "bat piñata", "bat pinata", "blue jerry", "golden jerry", "green jerry", "purple jerry", "shiny pig",
            "blue shark", "great white shark", "grim reaper", "jumpin' jack", "nightmare", "nurse shark",
            "phantom fisher", "scarecrow", "tiger shark", "werewolf", "abyssal miner", "alligator",
            "blue ringed octopus", "fiery scuttler", "puddle jumper", "silkbreeze", "the loch emperor",
            "sea emperor", "thunder", "water hydra", "yeti", "frog prince", "giant isopod", "lord jawbus",
            "nessie", "plhlegblast", "ragnarok", "reindrake", "titanoboa", "wiki tiki");

    private static final Set<String> SAFARI = HuntingTextParser.SAFARI_CRITTER_RARITIES.keySet().stream()
            .map(s -> s.toLowerCase(Locale.ROOT)).collect(Collectors.toUnmodifiableSet());
    private static final Pattern MODIFIER = Pattern.compile(
            "^(?:flaming|stormy|speedy|fortified|healthy|healing|boomer|stealth|young|unstable|holy|superior) +");
    private static final Pattern TIER = Pattern.compile(" (?:tier )?(?:[ivx]+|[1-9])$");
    private static final Pattern SPECIAL = Pattern.compile(
            "\\b(?:boss|mini-?boss|elite|special|runic|corrupted|sparkling|golden|rare|mythic|legendary|"
                    + "shiny|trophy|enraged|livid|dragon|summoned|quest|objective|target|npc|click|interact|pet)\\b"
                    + "|'s |^minion mob ");

    private ProtectedMobNames() {}

    static boolean keep(String name, IslandArea area, boolean dungeon) {
        if (SPECIAL.matcher(name).find()) return true;
        String base = TIER.matcher(name).replaceFirst("");
        if (ENCOUNTERS.contains(base)) return true;
        base = MODIFIER.matcher(base).replaceFirst("");
        if (ENCOUNTERS.contains(base)) return true;
        if (base.equals("watcher")) return area != IslandArea.THE_END;
        if (base.equals("blaze") && (area == IslandArea.NONE || dungeon)) return true;
        if (base.equals("wither guard") && area == IslandArea.NONE) return true;
        if (area == IslandArea.CRIMSON_ISLE && (base.equals("blaze") || base.equals("wither guard")
                || base.equals("mage guard") || base.equals("barbarian guard"))) return true;
        if (dungeon && (base.equals("guardian") || base.equals("golem"))) return true;
        return (area == IslandArea.CRITTER_SAFARI || area == IslandArea.NONE) && SAFARI.contains(base);
    }
}
