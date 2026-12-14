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
    void noGraceForIneligibleHostsAndNoReuseAfterReset() {
        var wolf = pack.getFirst();
        for (String reason : List.of("HIDDEN", "STUNNED", "OCCLUDED", "REPLACED")) {
            assertTrue(solver.trackOverlap(start, wolf.feet(), pack, "WAITING"));
            assertEquals(wolf, solver.target());
            assertTrue(solver.trackOverlap(start, wolf.feet(), pack.subList(1, 4), reason));
            assertNull(solver.target());
            assertEquals(reason, solver.reason());
        }
        solver.clear();
        assertFalse(solver.trackOverlap(null, wolf.feet(), pack, "WAITING"));
        assertFalse(solver.trackOverlap(start, start, pack, "WAITING"));
        assertNull(solver.target());
    }
}
