package cloudy.autume.addition.slayer;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static cloudy.autume.addition.slayer.WolfSlayerEvidence.*;
import static org.junit.jupiter.api.Assertions.*;

/** One clock and state per test. No world or config resets between consecutive cocoons. */
final class WolfCocoonTest {
    private static final String COCOON = "YOU COCOONED YOUR SLAYER BOSS";
    private static final String START = "SLAYER QUEST STARTED!";
    private static final String SLAIN = "NICE! SLAYER BOSS SLAIN!";
    private static final String COMPLETE = "SLAYER QUEST COMPLETE!";
    private static final long SECOND = TimeUnit.SECONDS.toNanos(1);
    private static final Sidebar FIGHT = sidebar(rows("Slay the boss!"));
    private static final Sidebar DONE = sidebar(rows("Boss slain!"));
    private static final Sidebar KILLS = sidebar(rows("11/45 Kills"));
    private final WolfSlayerState state = new WolfSlayerState();
    private final Boss original = pair();
    private final UUID body = UUID.randomUUID();

    private static List<String> rows(String status) {
        return List.of("SKYBLOCK", "Slayer Quest", "Sven Packmaster V", status);
    }

    private static Boss pair() {
        return new Boss(UUID.randomUUID(), UUID.randomUUID());
    }

    private WolfSlayerState.Snapshot fight(Boss boss, UUID wolf, long now) {
        return state.observe(FIGHT, boss, wolf, now, id -> false);
    }

    private void begin() {
        assertEquals(Phase.BOSS_ACTIVE, fight(original, body, 0).phase());
        assertTrue(state.onPublicGame(COCOON, 1));
        assertTrue(state.waitingForCocoon());
        assertFalse(state.snapshot(1).visible());
    }

    @Test
    void tenConsecutiveRespawnsSkipProgressAndDoNotInheritTheLastBoss() {
        Boss current = original;
        UUID currentBody = body;
        long now = 0;
        fight(current, currentBody, now);
        for (int round = 1; round <= 10; round++) {
            now += SECOND;
            if (round % 2 == 0) state.onPublicGame(SLAIN, now);
            if (round == 3) state.onPublicGame(START, now);
            assertTrue(state.onPublicGame(clean("  §r§c§l" + COCOON), now), "cocoon " + round);
            assertFalse(state.onPublicGame(COCOON, now + 1));
            if (round != 7) state.onPublicGame(COMPLETE, now + 2);
            if (round == 1) state.onPublicGame(START, now + 3);
            assertNull(fight(current, currentBody, now + SECOND).boss());
            assertNull(state.observe(null, null, now + 2 * SECOND).boss());
            assertEquals(Phase.COCOONED, state.observe(DONE, null, now + 3 * SECOND).phase());
            assertEquals(Phase.COCOONED, fight(null, null, now + 5 * SECOND).phase());
            current = pair();
            currentBody = UUID.randomUUID();
            now += 6 * SECOND;
            assertEquals(current, fight(current, currentBody, now).boss(), "respawn " + round);
            assertFalse(state.waitingForCocoon());
        }
        state.onPublicGame(SLAIN, ++now);
        assertEquals(Phase.COMPLETED, fight(pair(), UUID.randomUUID(), ++now).phase());
    }

    @Test
    void completionBeforeAndAfterAutomaticRestartCannotOverwriteCocoon() {
        for (var messages : List.of(
                List.of(SLAIN, COMPLETE, START, COCOON),
                List.of(COCOON, SLAIN, COMPLETE, START),
                List.of(START, COCOON + "!", SLAIN, COMPLETE),
                List.of(COMPLETE, COCOON, START, SLAIN),
                List.of(COCOON))) {
            state.reset();
            fight(original, body, 0);
            long now = 0;
            for (String line : messages) state.onPublicGame(line, ++now);
            assertEquals(Phase.COCOONED, state.observe(DONE, null, ++now).phase(), messages.toString());
            assertSame(Phase.BOSS_ACTIVE, fight(pair(), UUID.randomUUID(), 6 * SECOND).phase());
        }
    }

    @Test
    void aNewTitleAloneOrOldBodyCannotConsumeTheTransition() {
        begin();
        Boss next = new Boss(UUID.randomUUID(), original.ownerId());
        assertNull(fight(next, null, 2).boss());
        assertNull(fight(next, body, 3).boss());
        assertNull(fight(null, UUID.randomUUID(), 4).boss());
        assertNull(fight(original, UUID.randomUUID(), 5).boss());
        assertTrue(state.waitingForCocoon());
        assertEquals(next, fight(next, UUID.randomUUID(), 6).boss());
    }

    @Test
    void reusedNameplateRequiresOldBodyRemovalAndFreshVisibleBody() {
        begin();
        assertNull(state.observe(FIGHT, original, null, 2, body::equals).boss());
        assertNull(state.observe(FIGHT, original, body, 3, body::equals).boss());
        var next = UUID.randomUUID();
        assertNull(fight(original, next, 4).boss());
        assertEquals(original, state.observe(FIGHT, original, next, 5, body::equals).boss());
    }

    @Test
    void preciseTriggerOnlyAfterRecentPersonalEncounter() {
        assertFalse(state.onPublicGame(COCOON, 0));
        state.observe(KILLS, null, 1);
        assertFalse(state.onPublicGame(COCOON, 2));
        fight(original, body, 3);
        for (String line : List.of("CAUGHT! You cocooned a Sven Packmaster!", "YOU COCOONED YOUR SLAYER MINI-BOSS",
                "[MVP+] Test: " + COCOON, COCOON + " extra", COCOON + "!!")) {
            assertFalse(state.onPublicGame(line, 4), line);
            assertSame(original, state.snapshot(5).boss());
        }
        state.onPublicGame(COMPLETE, 6);
        assertFalse(state.onPublicGame(COCOON, 16 * SECOND));
        assertEquals(Phase.COMPLETED, fight(pair(), UUID.randomUUID(), 17 * SECOND).phase());
    }

    @Test
    void duplicatesAndBlankSidebarCannotExtendTheDeadline() {
        begin();
        long limit = 1 + WolfSlayerState.COCOON_WINDOW;
        assertFalse(state.onPublicGame(COCOON, limit - SECOND));
        assertEquals(Phase.COCOONED, state.observe(null, null, limit).phase());
        assertEquals(Phase.COMPLETED, fight(pair(), UUID.randomUUID(), limit + 1).phase());
        assertFalse(state.onPublicGame(COCOON, limit + 2));
        assertTrue(state.onPublicGame(START, limit + 3));
        assertEquals(Phase.BOSS_ACTIVE, fight(pair(), UUID.randomUUID(), limit + 4).phase());
    }

    @Test
    void deathFailureCancellationAndWorldChangeRevokePendingTransition() {
        for (String event : List.of("SLAYER QUEST FAILED!", "Your Slayer Quest has been cancelled!", "death")) {
            state.reset();
            begin();
            if (event.equals("death")) state.endCurrent(Phase.FAILED, 2);
            else state.onPublicGame(event, 2);
            assertFalse(state.waitingForCocoon());
            assertFalse(state.onPublicGame(COCOON, 3));
            assertEquals(Phase.FAILED, fight(pair(), UUID.randomUUID(), 4).phase());
        }
        state.reset();
        begin();
        state.reset();
        assertFalse(state.waitingForCocoon());
        assertFalse(state.onPublicGame(COCOON, 3));
    }

    @Test
    void normalProgressDifferentTierAndOtherSlayerUseOrdinaryLifecycle() {
        begin();
        assertEquals(Phase.SPAWNING, state.observe(KILLS, null, 2).phase());
        assertFalse(state.onPublicGame(COCOON, 3));
        state.reset();
        begin();
        var lower = sidebar(List.of("Slayer Quest", "Sven Packmaster IV", "Slay the boss!"));
        assertEquals(Phase.BOSS_DETECTED, state.observe(lower, null, 2).phase());
        assertFalse(state.onPublicGame(COCOON, 3));
        state.reset();
        begin();
        var other = selectQuest(List.of("Slayer Quest", "Voidgloom Seraph IV"), () -> rows("Slay the boss!"), true);
        assertTrue(other.otherQuest());
        state.invalidateCocoon(2);
        assertEquals(Phase.COMPLETED, fight(pair(), UUID.randomUUID(), 3).phase());
    }

    @Test
    void avoidStaleTabProgressDuringCocoonOnlyAndDoNotTrustAmbiguousSidebar() {
        var stale = List.of("Slayer:", "Sven Packmaster V", "11/45 Kills");
        assertEquals(Phase.SPAWNING, selectQuest(List.of(), () -> stale).wolf().phase());
        assertNull(selectQuest(List.of(), () -> stale, true).wolf());
        var ambiguous = selectQuest(List.of("Slayer Quest", "Sven Packmaster V", "Slayer Quest"),
                () -> fail("do not use Tab on a double header"), true);
        assertFalse(ambiguous.otherQuest());
        assertNull(ambiguous.wolf());
        var active = selectQuest(rows(""), () -> stale, true);
        assertEquals(Source.SIDEBAR, active.source());
        begin();
        assertEquals(Phase.BOSS_ACTIVE, state.observe(active.wolf(), pair(), UUID.randomUUID(), 2, id -> false).phase());
    }
}
