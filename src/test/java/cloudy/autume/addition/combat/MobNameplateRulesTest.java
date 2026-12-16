package cloudy.autume.addition.combat;

import cloudy.autume.addition.tracker.IslandArea;
import org.junit.jupiter.api.Test;

import java.util.List;

import static cloudy.autume.addition.combat.MobNameplateRules.*;
import static org.junit.jupiter.api.Assertions.*;

final class MobNameplateRulesTest {
    @Test
    void mobTypeIconsDoNotTurnAnOrdinaryNameIntoASpecialName() {
        assertEquals("graveyard zombie", ordinaryName("[Lv1] \uE084 Graveyard Zombie 100/100❤", IslandArea.HUB));
        assertEquals("crypt ghoul", ordinaryName("§8[§7Lv30§8] §2\uE084 §cCrypt Ghoul §a2,000/2,000❤", IslandArea.HUB));
        assertEquals("zombie villager", ordinaryName("[Lv1] \uE084 Zombie Villager 120/120❤", IslandArea.HUB));
        assertEquals("sea guardian", ordinaryName("[Lv10] ⚓♃ Sea Guardian 4,250/5,000\uE010", IslandArea.HUB));
        assertEquals("old wolf", ordinaryName("♧ Old Wolf 15k❤", IslandArea.HUB));
        assertEquals("howling spirit", ordinaryName("[Lv35] \uE071\uE073 Howling Spirit 2k❤", IslandArea.NONE));
        assertEquals("wither spectre", ordinaryName("[Lv70]\u00a0\uE085 \uE073\u200B Wither Spectre 1.2M❤\uFE0F", IslandArea.CRIMSON_ISLE));
        assertEquals("withermancer", ordinaryName("\uE085\uE081\uE073 Withermancer 1M/2M\uE010", IslandArea.NONE));
        assertEquals("super tank zombie", ordinaryName("\uE084 Super Tank Zombie 2M❤", IslandArea.NONE));
        assertEquals("zealot", ordinaryName("[Lv55] \uE078Zealot 13k❤", IslandArea.THE_END));
        assertEquals("nest endermite", ordinaryName("[Lv37] \uE074\uE078 Nest Endermite 1k❤", IslandArea.THE_END));
    }

    @Test
    void typeGlyphsDoNotOverrideProtectedMarkersOrObjectives() {
        for (String prefix : List.of("✯ ", "☠", "❗", "★", "➊", "\uE222", "\uE07F", "\uE087", "\uE088",
                "\uE084 ✯", "✯ \uE084", "\uE084 ☠", "\uE084 ❗", "\uE084\uE084\uE084\uE084")) {
            assertNull(ordinaryName("[Lv1] " + prefix + " Zombie 100❤", IslandArea.HUB), prefix);
        }
        for (String name : List.of("Revenant Champion", "Revenant Horror", "Power Dragon", "Packmaster Soul",
                "Bladesoul", "Special Zealot", "Golden Ghoul", "Runic Zombie", "Zombie \uE084", "Zombie ✯")) {
            assertNull(ordinaryName("[Lv150] \uE084 " + name + " 100k❤", IslandArea.NONE), name);
        }
        assertNull(ordinaryName("[Lv10] \uE07C Blaze 200❤", IslandArea.CRIMSON_ISLE));
        assertNull(ordinaryName("[Lv10] \uE085\uE081 Wither Guard 200❤", IslandArea.NONE));
        String name = ordinaryName("[Lv1] \uE084 Graveyard Zombie 100❤", IslandArea.HUB);
        assertEquals("graveyard zombie", name);
        assertTrue(targeted(name, objectives(List.of("Objective", "Kill 10 Zombies"), List.of())));
        assertFalse(targeted(name, objectives(List.of(), List.of("Slay 2 Wolves"))));
    }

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
    void bossesAndSpecialCreaturesAreProtectedEvenWithPlainHealth() {
        keep("Ashfang", "Barbarian Duke X", "Mage Outlaw", "Bladesoul", "Magma Boss", "Vanquisher",
                "Kada Knight", "Kuudra", "Apex Dragon", "Power Dragon", "Soul Dragon", "Ice Dragon",
                "Flame Dragon", "The Wither King", "Necron", "Maxor", "Goldor", "Storm", "The Watcher",
                "Shadow Assassin", "Lost Adventurer", "Frozen Adventurer", "Angry Archaeologist", "King Midas",
                "Superior Dragon", "Endstone Protector", "Special Zealot", "Scatha", "Thunder", "Lord Jawbus",
                "Golden Ghoul", "Key Guardian", "Broodmother", "Shiny Pig", "Littlefoot", "Beeheemoth",
                "Revenant Horror V", "Atoned Champion", "Conjoined Brood", "Mutant Tarantula", "Sven Follower",
                "Healthy Shadow Assassin", "Holy Lost Adventurer", "Redstone Warrior", "Woke Golem",
                "Mutant Giant", "The Diamond Giant", "Real Livid", "Spirit Bear", "Scarf", "Bonzo",
                "End Stone Protector", "Arachne's Keeper", "Bacte", "Chickzilla", "Water Snake",
                "Minos Inquisitor", "Bat Piñata", "Blue Shark", "Scary Jerry", "Blue Ringed Octopus",
                "Cloudy's Tank Zombie", "Cloudy’s Wolf", "Wumpa");
    }

    @Test
    void noNameCatalogueIsRequiredForOrdinaryHealthLabels() {
        assertEquals("uncatalogued creature", ordinaryName("[Lv41] Uncatalogued Creature 12k❤", IslandArea.NONE));
        assertEquals("frozen steve", ordinaryName("[Lv7] \uE079 Frozen Steve 8k/9k❤", IslandArea.HUB));
        assertEquals("cheeky tiki", ordinaryName("[Lv65] \uE075\uE086 Cheeky Tiki 750❤", IslandArea.TORRHUS_CANYON));
        assertEquals("tunnel-mite 2", ordinaryName("[Lv1,024] \uE083 Tunnel-Mite 2 88/200❤", IslandArea.GOLEMFORGE));
        assertEquals("寒霜甲虫", ordinaryName("[Lv42] 寒霜甲虫 1.2M❤", IslandArea.HUB));
        assertEquals("wither husk", ordinaryName("Wither Husk 500M\uE010", IslandArea.NONE));
        for (int i = 0; i < 128; i++) {
            assertEquals("crawler-" + i, ordinaryName("[Lv5] Crawler-" + i + " 150/200❤", IslandArea.HUB));
        }
    }

    @Test
    void unidentifiedTextPetsAndSpecialTypeGlyphsStayVisible() {
        for (String text : List.of("[Lv20] Horse", "[Lvl 100] Unknown 250❤", "[Lv99] Ammonite",
                "Unknown", "Health 250❤", "Max Health 40❤", "[NPC] Frank 100❤", "﴾ Wing 123❤ ﴿",
                "[Lv40] Cloudy's Creature 10❤", "Target 50❤", "Ash ✯ 2k❤", "Unknown 200❤\nCLICK"))
            assertNull(ordinaryName(text, IslandArea.HUB), text);
        for (char glyph : new char[]{'\uE077', '\uE07E', '\uE07F', '\uE080', '\uE082', '\uE087', '\uE088'})
            assertNull(ordinaryName("[Lv50] " + glyph + " New Encounter 5k❤", IslandArea.HUB));
        assertNull(ordinaryName("[Lv25] Guardian 100❤", IslandArea.NONE, true));
        assertEquals("guardian", ordinaryName("[Lv25] Guardian 100❤", IslandArea.HUB, false));
    }

    @Test
    void bossTitlesMatchTheWholeNameAfterHealthOrLevelChanges() {
        assertEquals("forest herald", bossTitle("§e﴾ [Lv108] \uE086 Forest Herald 5M/5M❤ ﴿"));
        assertEquals("forest herald", bossTitle("Boss: Forest Herald 82%"));
        assertNotEquals("forest", bossTitle("Forest Herald"));
        assertEquals("tunnel-mite 2", bossTitle("Tunnel-Mite 2"));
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
                "❗ Zombie", "Golden Zombie", "Quest Zombie", "Zombie Boss", "Zombie ➊", "Zombie ①",
                "Zombie ❶", "Sparkling Zombie")) {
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
        for (String line : List.of("100/100❤", "[Lv1] Zombie 100❤", "PlayerName",
                "[Lv50] ✯ Zombie 100❤", "[Lv500] ☠ Packmaster Soul 30M/40M❤"))
            assertFalse(isMarker(line), line);
    }

    @Test
    void completedQuestsAndNearbyWidgetNamesDoNotProtectUnrelatedMobs() {
        var goals = objectives(List.of("Objective", "⏣ Spider's Den"),
                List.of("Commissions:", "Goblin Slayer: DONE", "Sludge Slayer: 100%", "Yog Slayer: 13/13",
                        "Pet:", "[Lvl 100] Wolf", "Faction Quests:", "✔ Wither Spectres x5", "✖ Meadow Beetles x3"));
        for (String name : List.of("spider", "goblin", "sludge", "yog", "old wolf", "wither spectre"))
            assertFalse(targeted(name, goals), name);
        assertTrue(targeted("meadow beetle", goals));
        assertTrue(targeted("graveyard zombie", objectives(List.of("Kill 10 Zombies (2/10)"), List.of())));
        var specific = objectives(List.of("Kill 10 Lapis Zombies"), List.of());
        assertTrue(targeted("lapis zombie", specific));
        assertFalse(targeted("graveyard zombie", specific));
        assertFalse(targeted("zombie knight", specific));
        assertTrue(targeted("tunnel-mite", objectives(List.of("Slay 3 Tunnel-Mites"), List.of())));
    }
}
