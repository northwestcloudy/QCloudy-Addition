package cloudy.autume.addition.combat;

import cloudy.autume.addition.tracker.IslandArea;
import org.junit.jupiter.api.Test;

import java.util.List;

import static cloudy.autume.addition.combat.MobNameplateRules.*;
import static org.junit.jupiter.api.Assertions.*;

final class MobNameplateRulesTest {
    @Test
    void completeOrdinaryLabelsSupportRealHealthFormats() {
        assertEquals("zombie", ordinaryName("§8[§7Lv1§8] §cZombie §a99§f/§a100§c❤", IslandArea.HUB));
        assertEquals("crypt ghoul", ordinaryName("[Lv. 33]  Crypt Ghoul 1,700 / 2,000 ♥", IslandArea.HUB));
        assertEquals("zealot", ordinaryName("[Lv55] Zealot 13k\uE010", IslandArea.THE_END));
        assertEquals("wither spectre", ordinaryName("[Lv70] Wither Spectre 1.2M❤", IslandArea.CRIMSON_ISLE));
        assertEquals("skeleton master", ordinaryName("Skeleton Master 2.1M/4M❤", IslandArea.NONE));
        assertEquals("lapis zombie", ordinaryName("[Lv7]\u00a0Lapis Zombie 99/100❤", IslandArea.DEEP_CAVERNS));
    }

    @Test
    void slayerBossMinibossAndOwnedWolfRowsNeverMatchBaseMobNames() {
        keep("Sven Packmaster", "Packmaster Sven", "Packmaster Soul", "Revenant Horror", "Atoned Horror",
                "Voidgloom Seraph", "Inferno Demonlord", "Tarantula Broodfather", "Riftstalker Bloodfiend",
                "Revenant Champion", "Tarantula Beast", "Primordial Viscount", "Pack Enforcer", "Sven Alpha",
                "Voidling Radical", "Voidcrazed Maniac", "Flare Demon", "Alpha Chief", "Warrior Wolf", "Sven Pup");
        assertNull(ordinaryName("Cloudy's SLAYER BOSS", IslandArea.HUB));
    }

    @Test
    void bossesAndUnlistedCreaturesAreProtectedEvenWithPlainHealth() {
        keep("Ashfang", "Barbarian Duke X", "Mage Outlaw", "Bladesoul", "Magma Boss", "Vanquisher",
                "Kada Knight", "Kuudra", "Apex Dragon", "Power Dragon", "Soul Dragon", "Ice Dragon",
                "Flame Dragon", "The Wither King", "Necron", "Maxor", "Goldor", "Storm", "The Watcher",
                "Shadow Assassin", "Lost Adventurer", "Frozen Adventurer", "Angry Archaeologist", "King Midas",
                "Superior Dragon", "Endstone Protector", "Special Zealot", "Scatha", "Thunder", "Lord Jawbus",
                "Golden Ghoul", "Key Guardian", "Broodmother", "Shiny Pig", "Uncatalogued Creature");
    }

    @Test
    void ambiguousQuestNamesStayVisibleWhileTheIslandIsUnresolved() {
        for (String name : List.of("Blaze", "Wither Guard")) {
            String label = "[Lv10] " + name + " 200❤";
            assertNull(ordinaryName(label, IslandArea.NONE));
            assertNull(ordinaryName(label, IslandArea.CRIMSON_ISLE));
            assertNotNull(ordinaryName(label, IslandArea.HUB));
        }
        assertNotNull(ordinaryName("[Lv1] Zombie 100❤", IslandArea.NONE));
        assertNull(ordinaryName("[Lv10] Watcher 200❤", IslandArea.NONE));
        assertNotNull(ordinaryName("[Lv10] Watcher 200❤", IslandArea.THE_END));
    }

    private static void keep(String... names) {
        for (String name : names) assertNull(ordinaryName("[Lv150] " + name + " 100k❤", IslandArea.NONE), name);
    }

    @Test
    void specialDecorationsAreNotStrippedToMakeAnOrdinaryName() {
        for (String text : List.of("✯ Zombie", "Zombie ✪", "Runic Zombie", "☠ Zombie", "Corrupted Zombie",
                "❗ Zombie", "Golden Zombie", "Quest Zombie", "Zombie Boss", "Zombie ➊", "Sparkling Zombie")) {
            assertNull(ordinaryName("[Lv10] " + text + " 100❤", IslandArea.HUB), text);
        }
        for (String text : List.of("Zombie", "[Lv10] Zombie", "[Lvl 100] Zombie 2❤", "[Lv1] Zombie 100❤ CLICK",
                "Zombie 200❤\nSkeleton 100❤", "100/100❤", "[Lv1] Zombie 1,2,3❤", "§7[Lv2] Zombie 30❤ ✯"))
            assertNull(ordinaryName(text, IslandArea.HUB), text);
    }

    @Test
    void objectivesApplyToRelevantFamiliesButNotUnrelatedNamesOrFinishedSnapshots() {
        var goals = objectives(List.of("Objective", "Kill 10 Zombies", "Slay Wolves"),
                List.of("Commissions:", "Ice Walker Slayer", "Faction Quests:", "✖ Wither Spectres x5"));
        for (String name : List.of("zombie", "lapis zombie", "zombie soldier", "old wolf", "ice walker", "wither spectre"))
            assertTrue(targeted(name, goals), name);
        for (String name : List.of("pig", "skeleton", "creeper", "slime"))
            assertFalse(targeted(name, goals), name);
        assertTrue(targeted("enderman", objectives(List.of(), List.of("Slay 3 Endermen"))));
        assertFalse(targeted("pig", objectives(List.of("Hunt Pigmen"), List.of())));
        assertFalse(targeted("spider", objectives(List.of("⏣ Spider's Den"), List.of())));
        assertFalse(targeted("zombie", objectives(List.of(), List.of())));
    }

    @Test
    void separateQuestLinesAndEliteMarkersAreProtected() {
        for (String marker : List.of("§eCLICK", "!", "❗", "Talk to Baker", "Quest Target", "✯", "SLAYER BOSS"))
            assertTrue(isMarker(marker), marker);
        for (String line : List.of("100/100❤", "[Lv1] Zombie 100❤", "PlayerName"))
            assertFalse(isMarker(line), line);
    }
}
