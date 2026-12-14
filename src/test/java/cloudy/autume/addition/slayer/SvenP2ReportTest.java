package cloudy.autume.addition.slayer;

import org.junit.jupiter.api.Test;

import static cloudy.autume.addition.slayer.SvenP2Solver.Chief;
import static cloudy.autume.addition.slayer.SvenP2Solver.Evidence;
import static cloudy.autume.addition.slayer.SvenP2Report.End;
import static org.junit.jupiter.api.Assertions.*;

class SvenP2ReportTest {
    @Test
    void endedKeepsTheFirstEndCauseAndTheActualFightCounts() {
        var report = new SvenP2Report();
        report.begin();
        report.observe(true, true, true, 4, 3, 2, 0, 0, Evidence.SOUL);
        report.capture();
        report.capture();
        report.observe(true, true, true, 4, 4, 0, 0, 0, Evidence.SOUL);
        report.observe(true, true, false, 4, 4, 0, 0, 0, Evidence.NONE);
        report.observe(true, true, true, 4, 1, 0, 1, 0, Evidence.NONE);
        report.finish(End.COMPLETE);
        report.finish(End.SIDEBAR);
        report.observe(false, false, false, 0, 0, 0, 0, 0, Evidence.NONE);
        String summary = report.status("UNBOUND [NONE, 0/0]");
        assertTrue(summary.startsWith("ENDED | LAST=SOUL own=4 seen=4 soul=2 angry=1 sound=0 pick=1/2 render=1 end=COMPLETE"));
        report.begin();
        assertFalse(report.summary().contains("LAST="));
        assertTrue(report.summary().contains("pick=0/0"));
        report.clear();
        assertEquals("", report.summary());
    }

    @Test
    void distinguishesMissingPhaseEmptyPackNoEvidenceAndMissingRenderCapture() {
        var report = new SvenP2Report();
        report.begin();
        assertTrue(report.summary().contains("NO_BODY"));
        report.observe(true, false, true, 4, 0, 0, 0, 0, Evidence.NONE);
        assertTrue(report.summary().contains("NO_P2_HP"));
        report.observe(true, true, true, 4, 0, 0, 0, 0, Evidence.NONE);
        assertTrue(report.summary().contains("NO_CANDIDATE"));
        report.observe(true, true, true, 4, 3, 0, 0, 0, Evidence.NONE);
        assertTrue(report.summary().contains("NO_MATCH"));
        report.observe(true, true, true, 4, 3, 0, 0, 0, Evidence.OWNER);
        report.finish(End.DEATH);
        report.capture();
        assertTrue(report.summary().contains("NO_RENDER"));
    }

    @Test
    void distinguishesOneLateExtractionFromActualTintAndASecondMissedSegment() {
        var report = new SvenP2Report();
        report.begin();
        report.observe(true, true, true, 4, 4, 0, 25, 3, Evidence.NONE, null, "WAITING");
        report.observe(true, true, true, 4, 4, 0, 5, 0, Evidence.MOTION_ANGRY, Chief.RANGER, "NONE");
        long token = report.captureP2();
        assertNotEquals(0, token);
        report.observe(true, true, false, 4, 4, 0, 15, 3, Evidence.NONE, null, "VISIBLE");
        report.tint(token);
        report.observe(true, true, true, 4, 4, 0, 30, 4, Evidence.NONE, null, "CONFLICT");
        assertEquals(0, report.captureP2());
        report.finish(End.SIDEBAR);
        assertEquals("ENDED | LAST=MOTION_ANGRY own=4 seen=4 soul=0 angry=60 sound=7 pick=1/2 render=1 end=SIDEBAR"
                + " | #1 RANGER@2 ticks=1/2 run=1 swap=0 lost=0 ext=1 tint=0 via=MOTION_ANGRY NO_DRAW"
                + " | #2 -@- ticks=0/1 run=0 swap=0 lost=0:CONFLICT ext=0 tint=0 MISS conflict=1", report.status("UNBOUND"));
    }

    @Test
    void countsTicksSeparatelyFromMultipleDrawsAndRecoversAfterOcclusion() {
        var report = new SvenP2Report();
        report.begin();
        pick(report, Chief.WARRIOR);
        long first = report.captureP2();
        long second = report.captureP2();
        assertNotEquals(first, second);
        report.tint(second);
        report.tint(first);
        report.tint(second);
        pick(report, Chief.WARRIOR);
        waitForTarget(report, "OCCLUDED");
        assertEquals(0, report.captureP2());
        waitForTarget(report, "WAITING");
        report.begin(); // A repeated owner scan does not start a new fight.
        pick(report, Chief.WARRIOR);
        report.tint(report.captureP2());
        pick(report, Chief.HOWLING);
        pick(report, Chief.HOWLING);
        pick(report, Chief.HOWLING);
        assertTrue(report.summary().endsWith("pick=1/1 render=1 | #1 WARRIOR@1>HOWLING ticks=6/8"
                + " run=3 swap=1 lost=1:OCCLUDED ext=3 tint=4 via=SOUL"));
        waitForTarget(report, "STUNNED");
        waitForTarget(report, "NO_CANDIDATE");
        assertTrue(report.summary().contains("ticks=6/10 run=3 swap=1 lost=2:STUNNED"));
    }

    @Test
    void rejectsStaleRenderStatesAcrossResetCompletionAndWorldChange() {
        var report = new SvenP2Report();
        assertEquals(0, report.captureP2());
        report.begin();
        pick(report, Chief.RANGER);
        long old = report.captureP2();
        report.endSegment();
        assertEquals(0, report.captureP2());
        pick(report, Chief.EXPLOSIVE);
        report.tint(old);
        long active = report.captureP2();
        report.tint(0);
        report.tint(old);
        report.tint(active + 1);
        report.tint(active);
        report.finish(End.COMPLETE);
        report.tint(active);
        assertEquals(0, report.captureP2());
        assertTrue(report.summary().contains("pick=2/2 render=2 end=COMPLETE"));
        assertTrue(report.summary().endsWith("#2 EXPLOSIVE@1 ticks=1/1 run=1 swap=0 lost=0 ext=1 tint=1 via=SOUL"));
        report.begin();
        pick(report, Chief.HOWLING);
        long next = report.captureP2();
        report.tint(active);
        assertTrue(report.summary().endsWith("ext=1 tint=0 via=SOUL NO_DRAW"));
        report.clear();
        report.begin();
        pick(report, Chief.WARRIOR);
        long fresh = report.captureP2();
        report.tint(next);
        report.tint(fresh);
        assertTrue(report.summary().endsWith("#1 WARRIOR@1 ticks=1/1 run=1 swap=0 lost=0 ext=1 tint=1 via=SOUL"));
    }

    @Test
    void distinguishesStillWaitingFromAMissedRoundAndADelayedCorrectedPick() {
        var report = new SvenP2Report();
        report.begin();
        waitForTarget(report, "SINGLE_SOUL");
        waitForTarget(report, "WAITING");
        assertTrue(report.summary().endsWith(":SINGLE_SOUL ext=0 tint=0 WAIT"));
        report.endSegment();
        for (int i = 0; i < 38; i++) waitForTarget(report, i == 3 ? "CONFLICT" : "WAITING");
        report.observe(true, true, true, 4, 4, 0, 1, 0, Evidence.SOUL_ASSIST, Chief.HOWLING, "NONE");
        report.tint(report.captureP2());
        pick(report, Chief.WARRIOR);
        assertTrue(report.summary().contains("tint=0 MISS | #2 HOWLING@39>WARRIOR"));
        assertTrue(report.summary().endsWith("via=SOUL_ASSIST>SOUL conflict=1"));
    }

    @Test
    void maskedSelectionCanRecoverWithoutCreditingAHiddenDraw() {
        var report = new SvenP2Report();
        report.begin();
        pick(report, Chief.RANGER);
        assertEquals(0, report.captureP2(false));
        assertTrue(report.summary().contains("pick=1/1 render=0"));
        assertTrue(report.summary().endsWith("ext=1 tint=0 via=SOUL NO_DRAW masked=1"));
        report.tint(report.captureP2(true));
        assertTrue(report.summary().contains("pick=1/1 render=1"));
        assertTrue(report.summary().endsWith("ext=2 tint=1 via=SOUL masked=1"));
    }

    @Test
    void keepsOnlyFourRecentSegmentsAndNeverEchoesArbitraryReasons() {
        var report = new SvenP2Report();
        report.begin();
        for (int i = 0; i < 100; i++) {
            waitForTarget(report, "player name and coordinates".repeat(100));
            report.endSegment();
        }
        String summary = report.summary();
        assertTrue(summary.contains("pick=0/100 render=0 | #97 "));
        assertTrue(summary.contains("#100 -@- ticks=0/1 run=0 swap=0 lost=0:OTHER ext=0 tint=0"));
        assertEquals(4, summary.chars().filter(c -> c == '#').count());
        assertFalse(summary.contains("player"));
        assertTrue(summary.length() < 512);
    }

    private static void pick(SvenP2Report report, Chief chief) {
        report.observe(true, true, true, 4, 4, 2, 0, 0, Evidence.SOUL, chief, "NONE");
    }

    private static void waitForTarget(SvenP2Report report, String reason) {
        report.observe(true, true, true, 4, 4, 0, 0, 0, Evidence.NONE, null, reason);
    }
}
