package cloudy.autume.addition.slayer;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static cloudy.autume.addition.slayer.SvenP2Solver.*;
import static cloudy.autume.addition.slayer.WolfSlayerEvidence.*;
import static org.junit.jupiter.api.Assertions.*;

/** Constructed client destinations of already confirmed, visible Chiefs. */
final class SvenP2OverlapTest {
    private final SvenP2Solver solver = new SvenP2Solver();
    private final BossLabel p2 = bossLabel("Packmaster Soul 35M/60M❤");
    private final Vec3 start = new Vec3(0, 70, 0);
    private final List<Candidate> pack = Stream.of(Chief.values()).map(type -> {
        Vec3 pos = start.add(5 * (type.ordinal() + 1), 0, 0);
        return new Candidate(type, UUID.randomUUID(), pos, pos.add(0, 1.5, 0));
    }).toList();

    private Candidate moving(Candidate source, Vec3 destination) {
        return new Candidate(source.type(), source.id(), source.feet(), source.name(), false, destination);
    }

    private void visible(Vec3 from, Vec3 destination, List<Candidate> confirmed) {
        solver.update(p2, null, true, false, confirmed, List.of());
        solver.observeVisibleLanding(from, destination, confirmed);
        assertNull(solver.target(), "never highlight a Chief while the boss is visible");
    }

    @Test
    void firstHiddenSampleConsumesALandingOneOrTwoTicksEarlierForEveryChief() {
        for (Candidate wolf : pack) {
            for (int lead = 1; lead <= 2; lead++) {
                Vec3 end = wolf.endpoint().add(.2, 0, 0);
                visible(null, start, pack);
                visible(start, end, pack);
                if (lead == 2) visible(end, end, pack);
                assertTrue(solver.trackOverlap(end, end, pack, "WAITING"));
                assertEquals(wolf, solver.target());
                assertEquals(Evidence.OVERLAP, solver.evidence());
            }
        }
    }

    @Test
    void revealAtLastHostCannotBeReusedByAnImmediateSecondPossession() {
        for (var wolf : pack) {
            assertTrue(solver.trackOverlap(start, wolf.endpoint(), pack, "WAITING"));
            assertEquals(wolf, solver.target());
            visible(null, wolf.endpoint(), pack);
            assertFalse(solver.trackOverlap(wolf.endpoint(), wolf.endpoint(), pack, "WAITING"));
            assertNull(solver.target());
        }
    }

    @Test
    void latePhaseConfirmationRequiresUninterruptedUniqueContact() {
        for (var wolf : pack) {
            Vec3 end = wolf.endpoint();
            visible(start, end, pack);
            for (int i = 0; i < 3; i++) {
                solver.awaitHealth(end, pack);
                assertNull(solver.target());
                assertNull(solver.lock());
            }
            assertTrue(solver.trackOverlap(end, end, pack, "WAITING"));
            assertEquals(wolf, solver.target());
            solver.awaitHealth(end, pack);
            assertNull(solver.target());
            var replacement = new Candidate(wolf.type(), UUID.randomUUID(), wolf.feet(), wolf.name());
            for (List<Candidate> gap : List.of(List.<Candidate>of(), List.of(replacement), List.of(wolf, replacement))) {
                visible(start, end, pack);
                solver.awaitHealth(end, gap);
                solver.awaitHealth(end, pack);
                assertFalse(solver.trackOverlap(end, end, pack, "WAITING"));
                assertNull(solver.target());
            }
        }
    }

    @Test
    void movingChiefAndBossCompareDestinationsBeforeInvisibility() {
        Candidate host = moving(pack.getFirst(), start.add(8, 0, 4));
        Vec3 end = host.endpoint().add(.25, 0, 0);
        visible(start, end, List.of(host));
        assertTrue(solver.trackOverlap(end, end, List.of(host), "WAITING"));
        assertEquals(host, solver.target());
    }

    @Test
    void oldOrStationaryContactNeverArmsAndARejectedLandingIsNotReplayed() {
        var wolf = pack.getFirst();
        Vec3 end = wolf.endpoint();
        visible(null, end, pack);
        visible(end, end, pack);
        assertFalse(solver.trackOverlap(end, end, pack, "WAITING"));
        visible(start, end, pack);
        visible(end, end, pack);
        visible(end, end, pack);
        assertFalse(solver.trackOverlap(end, end, pack, "WAITING"), "3 tick old contact");
        var replacement = new Candidate(wolf.type(), UUID.randomUUID(), wolf.feet(), wolf.name());
        for (var changed : List.of(List.of(replacement), List.of(wolf, moving(pack.getLast(), end)))) {
            visible(start, end, pack);
            assertFalse(solver.trackOverlap(end, end, changed, "WAITING"));
            assertFalse(solver.trackOverlap(end, end, pack, "WAITING"), "first hidden sample already consumed");
            assertNull(solver.target());
        }
    }

    @Test
    void vulnerabilityResetOrAnAmbiguousArrivalDiscardsThePendingHost() {
        var wolf = pack.getFirst();
        Vec3 end = wolf.endpoint();
        visible(start, end, List.of(wolf, moving(pack.getLast(), end)));
        assertFalse(solver.trackOverlap(end, end, pack, "WAITING"));
        visible(start, end, pack);
        solver.update(p2, null, false, true, pack, List.of());
        assertFalse(solver.trackOverlap(end, end, pack, "WAITING"));
        visible(start, end, pack);
        solver.clear();
        assertFalse(solver.trackOverlap(end, end, pack, "WAITING"));
    }

    @Test
    void departureAndTinyCorrectionsAreNotLandingsEvenOnTopOfAWolf() {
        Vec3 stale = pack.getFirst().feet();
        assertFalse(solver.trackOverlap(stale, stale, pack, "WAITING"));
        assertFalse(solver.trackOverlap(stale, stale.add(.001, 0, 0), pack, "WAITING"));
        assertNull(solver.target());
        assertTrue(solver.trackOverlap(stale, start, pack, "WAITING"));
        assertNull(solver.target());
        assertEquals("NO_OVERLAP", solver.reason());
    }

    @Test
    void evenAShortMoveAcrossTheContactBoundaryIsImmediate() {
        Vec3 wolf = pack.getFirst().feet();
        assertTrue(solver.trackOverlap(wolf.add(1.01, 0, 0), wolf.add(1, 0, 0), pack, "WAITING"));
        assertEquals(pack.getFirst(), solver.target());
    }

    @Test
    void everyHostOnItsFirstLandingSampleIncludingAfterVulnerable() {
        for (Candidate wolf : pack) {
            assertTrue(solver.trackOverlap(start, wolf.feet().add(0, .4, 0), pack, "WAITING"));
            assertEquals(wolf, solver.target());
            assertEquals(Evidence.OVERLAP, solver.evidence());
            solver.update(p2, null, false, true, pack, List.of());
            assertNull(solver.target());
            assertFalse(solver.trackOverlap(start, start, pack, "WAITING"));
        }
    }

    @Test
    void bothDestinationsWinOverAnUnrelatedWolfAtInterpolatedFeet() {
        Candidate left = pack.getFirst(), right = pack.getLast();
        Candidate host = moving(right, left.feet());
        var swapped = List.of(host, moving(left, right.feet()));
        assertTrue(solver.trackOverlap(start, left.feet(), swapped, "WAITING"));
        assertEquals(host, solver.target());
    }

    @Test
    void ambiguousAndDifferentFloorsStayDarkThenResolveImmediately() {
        Candidate wolf = pack.getFirst();
        var overlap = List.of(wolf, moving(pack.getLast(), wolf.feet().add(0, 0, .5)));
        assertTrue(solver.trackOverlap(start, wolf.feet(), overlap, "WAITING"));
        assertEquals("CONFLICT", solver.reason());
        assertNull(solver.target());
        assertTrue(solver.trackOverlap(start, wolf.feet().add(0, 1.1, 0), pack, "WAITING"));
        assertNull(solver.target());
        assertTrue(solver.trackOverlap(start, wolf.feet(), pack, "WAITING"));
        assertEquals(wolf, solver.target());
    }

    @Test
    void landingOverridesEarlierPublicCueAndCannotBeStolenOnSeparation() {
        Candidate provisional = pack.getFirst(), actual = pack.getLast();
        solver.update(p2, provisional.name(), false, false, pack, List.of());
        assertEquals(Evidence.NAME, solver.evidence());
        assertTrue(solver.trackOverlap(start, actual.feet(), pack, "WAITING"));
        assertEquals(actual, solver.target());
        assertTrue(solver.trackOverlap(start, actual.feet().add(2, 0, 0), pack, "WAITING"));
        assertEquals(actual, solver.target());
        assertTrue(solver.trackOverlap(start, start, pack, "WAITING"));
        assertNull(solver.target());
        assertEquals(Evidence.NONE, solver.evidence());
        assertTrue(solver.trackOverlap(start, provisional.feet(), pack, "WAITING"));
        assertEquals(provisional, solver.target());
    }

    @Test
    void shortGapsStayDarkThenResumeOnlyTheSameHostWithinHoldDistance() {
        var wolf = pack.getFirst();
        Vec3 end = wolf.endpoint();
        Vec3 drift = end.add(1.2, 0, 0);
        for (String reason : List.of("OCCLUDED", "LABEL_GAP")) {
            for (int gap : List.of(1, 3, 4)) {
                solver.clear();
                assertTrue(solver.trackOverlap(start, drift, pack, "WAITING"));
                assertNull(solver.target(), "the hold radius cannot start a new selection");
                solver.trackOverlap(start, end, pack, "WAITING");
                assertEquals(wolf, solver.target());
                for (int i = 0; i < gap; i++) {
                    solver.trackOverlap(start, drift, pack.subList(1, 4), reason);
                    assertNull(solver.target());
                    assertEquals(Evidence.NONE, solver.evidence());
                    assertEquals(reason, solver.reason());
                }
                solver.trackOverlap(start, drift, pack, "WAITING");
                assertEquals(gap <= 3 ? wolf : null, solver.target());
            }
        }
    }

    @Test
    void returningAfterCoverCannotStealAFreshUniqueLandingOrTransferToAnotherUuid() {
        var first = pack.getFirst();
        var next = pack.getLast();
        for (var oldFirst : List.of(true, false)) {
            solver.clear();
            solver.trackOverlap(start, first.endpoint(), pack, "WAITING");
            solver.trackOverlap(start, first.endpoint(), pack.subList(1, 4), "OCCLUDED");
            var returning = moving(first, next.endpoint().add(1.2, 0, 0));
            var candidates = oldFirst ? List.of(returning, next) : List.of(next, returning);
            solver.trackOverlap(start, next.endpoint(), candidates, "WAITING");
            assertEquals(next, solver.target());
        }
        solver.trackOverlap(start, next.endpoint(), List.of(), "LABEL_GAP");
        var replacement = new Candidate(next.type(), UUID.randomUUID(), next.feet(), next.name());
        solver.trackOverlap(start, next.endpoint().add(1.2, 0, 0), List.of(replacement), "WAITING");
        assertNull(solver.target());
    }

    @Test
    void noGraceForIneligibleHostsAndNoReuseAfterReset() {
        var wolf = pack.getFirst();
        for (String reason : List.of("HIDDEN", "STUNNED", "RANGE", "REPLACED")) {
            assertTrue(solver.trackOverlap(start, wolf.feet(), pack, "WAITING"));
            assertEquals(wolf, solver.target());
            assertTrue(solver.trackOverlap(start, wolf.feet(), pack.subList(1, 4), reason));
            assertNull(solver.target());
            assertNull(solver.lock());
            assertEquals(reason, solver.reason());
        }
        solver.clear();
        assertFalse(solver.trackOverlap(null, wolf.feet(), pack, "WAITING"));
        assertFalse(solver.trackOverlap(start, start, pack, "WAITING"));
        assertNull(solver.target());
    }
}
