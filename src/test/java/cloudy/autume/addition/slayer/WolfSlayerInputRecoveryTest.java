package cloudy.autume.addition.slayer;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static cloudy.autume.addition.slayer.WolfSlayerContext.Context;
import static cloudy.autume.addition.slayer.WolfSlayerEvidence.*;
import static org.junit.jupiter.api.Assertions.*;

class WolfSlayerInputRecoveryTest {
    private static final List<String> ALPHA = List.of("SKYBLOCK ALPHA", "⏣ Moonglade Marsh");
    private static final List<String> WOLF_TAB =
            List.of("Profile: Example", "", "Slayer:", "", "Sven Packmaster Tier 5", "(900/4.8k) Combat XP", "");

    @Test
    void officialAlphaRequiresMatchingVisibleSkyBlockEvidence() {
        assertEquals(Context.ALPHA_SIDEBAR, WolfSlayerContext.resolve(false, "", true, ALPHA));
        assertEquals(Context.ALPHA_SIDEBAR, WolfSlayerContext.resolve(false, "", true,
                List.of("ALPHA SKYBLOCK", "Slayer Quest", "Sven Packmaster V")));
        assertEquals(Context.UNCONFIRMED, WolfSlayerContext.resolve(false, "", false, ALPHA));
        assertEquals(Context.UNCONFIRMED, WolfSlayerContext.resolve(false, "", true,
                List.of("SKYBLOCK ALPHA", "")));
        assertEquals(Context.UNCONFIRMED, WolfSlayerContext.resolve(false, "", true,
                List.of("Bed Wars", "Slayer Quest", "Sven Packmaster V")));
    }

    @Test
    void explicitOtherServerModeVetoesAlphaAndOldSharedContext() {
        assertEquals(Context.UNCONFIRMED, WolfSlayerContext.resolve(true, "BEDWARS", true, ALPHA));
        assertEquals(Context.SHARED, WolfSlayerContext.resolve(false, "SKYBLOCK", false, List.of()));
        assertEquals(Context.SHARED, WolfSlayerContext.resolve(true, "", false, List.of()));
    }

    @Test
    void alphaSlayerCanBeReadFromVanillaTabWithoutSidebarQuestRows() {
        var read = selectQuest(ALPHA, () -> WOLF_TAB);
        assertEquals(Source.TAB, read.source());
        assertEquals("V", read.wolf().quest().tier());
        assertEquals("Packmaster Soul", read.wolf().quest().name());
        assertEquals(.1875, read.wolf().progress().ratio(), 1e-8);
    }

    @Test
    void restlessCaveKillCountSuppressesAnyNearbyBossAndStaleTab() {
        var read = selectQuest(List.of("SKYBLOCK", "⏣ Restless Cave", "Slayer Quest", "Sven Packmaster V",
                "11/45 Kills", "www.hypixel.net"), () -> fail("kill count is authoritative"));
        assertEquals(Source.SIDEBAR, read.source());
        assertEquals(Phase.SPAWNING, read.wolf().phase());
        assertEquals(11, read.wolf().progress().current());
        assertEquals(45, read.wolf().progress().goal());
        var boss = new Boss(UUID.randomUUID(), UUID.randomUUID());
        var state = new WolfSlayerState();
        assertNull(state.observe(read.wolf(), boss, 1).boss());
        var fight = sidebar(List.of("Slayer Quest", "Sven Packmaster V", "Slay the boss!"));
        assertSame(boss, state.observe(fight, boss, 2).boss());
        assertNull(state.observe(read.wolf(), boss, 3).boss());
        for (String bad : List.of("46/45 Kills", "11/0 Kills", "9999999999999/45 Kills")) {
            assertNull(sidebar(List.of("Slayer Quest", "Sven Packmaster V", bad)).progress());
        }
    }

    @Test
    void formattingAndDecorationsDoNotBreakSidebarOrTab() {
        var lines = List.of("§aSlay\u200Ber Quest", "☠ Sven Pa\uE201ckmaster\u00a0V", "11/45 Ki\u200Dlls");
        assertEquals(Phase.SPAWNING, sidebar(lines).phase());
        assertEquals(Phase.SPAWNING, selectQuest(ALPHA, () -> lines).wolf().phase());
    }

    @Test
    void sidebarPhaseWinsWithoutScanningTab() {
        var read = selectQuest(List.of("SKYBLOCK", "Slayer Quest:", "Sven Packmaster Tier V", "Slay the boss!"),
                () -> fail("a complete sidebar section must not read Tab"));
        assertEquals(Source.SIDEBAR, read.source());
        assertEquals(Phase.BOSS_DETECTED, read.wolf().phase());
    }

    @Test
    void tabFillsUnreadablePhaseOnlyForSameQuest() {
        var same = selectQuest(List.of("SKYBLOCK", "Slayer Quest:", "Packmaster Soul", ""),
                () -> WOLF_TAB);
        assertEquals(Source.TAB, same.source());
        var different = selectQuest(List.of("SKYBLOCK", "Slayer Quest:", "Sven Packmaster IV", ""),
                () -> WOLF_TAB);
        assertEquals(Source.SIDEBAR, different.source());
        assertEquals(Phase.QUEST_ACTIVE, different.wolf().phase());
    }

    @Test
    void otherSlayerInSidebarCannotActivateStaleWolfTab() {
        var read = selectQuest(List.of("SKYBLOCK", "Slayer Quest", "Voidgloom Seraph IV", "Slay the boss!"),
                () -> fail("explicit non-Wolf sidebar is authoritative"));
        assertEquals(Source.NONE, read.source());
        assertNull(read.wolf());
    }

    @Test
    void uniquelyOwnedBossCanConfirmMissingPhaseButCannotOverrideKnownXp() {
        var q = sidebar(List.of("SKYBLOCK", "Slayer Quest", "Sven Packmaster V", "Unrecognized line"));
        assertEquals(Phase.QUEST_ACTIVE, q.phase());
        var label = bossLabel("☠ [Lv246] Sven Packmaster Tier 5 50M❤");
        assertEquals("Packmaster Soul", label.name());
        var boss = new Boss(UUID.randomUUID(), UUID.randomUUID());
        var state = new WolfSlayerState();
        assertSame(boss, state.observe(q, boss, 1).boss());
        var next = selectQuest(ALPHA, () -> WOLF_TAB).wolf();
        assertNull(state.observe(next, boss, 2).boss());
        assertEquals("5", bossLabel("Sven Packmaster 5 ❤").health());
    }

    @Test
    void diagnosticReportsGateFailureEvenWhenNoQuestIsReadable() {
        var debug = new WolfSlayerDiagnostics();
        debug.start(0);
        debug.readiness(new WolfSlayerClient.Health(WolfSlayerClient.Stage.SKYBLOCK_NOT_CONFIRMED,
                Context.UNCONFIRMED, Source.NONE), 1);
        assertEquals(2, debug.lines().size());
        assertTrue(debug.lines().getLast().contains("stage=SKYBLOCK_NOT_CONFIRMED"));
    }
}
