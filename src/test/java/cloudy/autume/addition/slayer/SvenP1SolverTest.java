package cloudy.autume.addition.slayer;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static cloudy.autume.addition.slayer.SvenP2Solver.Candidate;
import static cloudy.autume.addition.slayer.SvenP2Solver.Chief;
import static cloudy.autume.addition.slayer.WolfSlayerEvidence.bossLabel;
import static org.junit.jupiter.api.Assertions.*;

final class SvenP1SolverTest {
    private final SvenP1Solver flight = new SvenP1Solver();
    private final Candidate east = wolf(Chief.WARRIOR, 6, 0);
    private final Candidate north = wolf(Chief.RANGER, 0, -6);
    private final Candidate west = wolf(Chief.HOWLING, -6, 0);
    private final Candidate south = wolf(Chief.EXPLOSIVE, 0, 6);
    private final List<Candidate> pack = List.of(east, north, west, south);

    private static Candidate wolf(Chief type, double x, double z) {
        var pos = new Vec3(x, 0, z);
        return new Candidate(type, UUID.randomUUID(), pos, pos.add(0, 1.5, 0));
    }

    private void fly(Vec3 position, Vec3... bursts) {
        flight.fly(position, pack, true, List.of(bursts));
    }

    private void approach(Candidate wolf) {
        fly(Vec3.ZERO);
        fly(wolf.feet().scale(.1));
        assertEquals(wolf, flight.preview());
        assertNull(flight.target());
    }

    private void hide(Vec3 destination) {
        flight.possess(destination, pack, "WAITING", List.of());
    }

    @Test
    void phaseRangesDoNotOverlapEvenWhenHealthIsRounded() {
        for (String hp : List.of("60M", "58.5M", "40,000,001")) {
            var label = bossLabel("Packmaster Soul " + hp + "/60M❤");
            assertTrue(SvenP1Solver.inPhase(label), hp);
            assertFalse(SvenP2Solver.inPhase(label));
        }
        var boundary = bossLabel("Packmaster Soul 40M/60M❤");
        assertTrue(SvenP2Solver.inPhase(boundary));
        assertFalse(SvenP1Solver.inPhase(boundary));
        assertFalse(SvenP1Solver.inPhase(bossLabel("Packmaster Soul 60.1M❤")));
        assertFalse(SvenP1Solver.inPhase(bossLabel("Packmaster Soul")));
        assertFalse(SvenP1Solver.inPhase(bossLabel("Sven Packmaster IV 55M❤")));
        var p3 = bossLabel("Packmaster Soul 20M❤");
        assertFalse(SvenP1Solver.inPhase(p3));
        assertFalse(SvenP2Solver.inPhase(p3));
        assertFalse(SvenP1Solver.inPhase(null));
    }

    @Test
    void eachGlidePreviewsImmediatelyButOnlyTheFirstActualContactConfirms() {
        for (Candidate wolf : pack) {
            approach(wolf);
            hide(Vec3.ZERO);
            assertNull(flight.preview());
            assertNull(flight.target());
            hide(wolf.feet().add(0, 1, 0));
            assertEquals(wolf, flight.target());
            for (int i = 0; i < 20; i++) hide(wolf.feet().add(0, 2, 0));
            assertEquals(wolf, flight.target());
            fly(Vec3.ZERO);
            assertNull(flight.target());
            assertFalse(flight.armed());
        }
    }

    @Test
    void anActualLandingOverridesTheHeadingAndTrail() {
        approach(east);
        fly(east.feet(), east.feet().add(0, .5, 0));
        hide(north.feet());
        assertEquals(north, flight.target());
        hide(west.feet());
        assertEquals(west, flight.target());
        hide(west.feet().add(0, 2.01, 0));
        assertNull(flight.target());
        assertFalse(flight.armed());
    }

    @Test
    void hoverJitterInstantTeleportAndHiddenShuffleCannotArmALanding() {
        fly(Vec3.ZERO);
        fly(new Vec3(.29, 3, 0), east.feet());
        assertNull(flight.preview());
        fly(east.feet());
        hide(east.feet());
        assertNull(flight.target());
        flight.clear();
        approach(east);
        flight.fly(new Vec3(1, 0, 0), List.of(), false, List.of());
        hide(east.feet());
        assertNull(flight.target());
        assertNull(flight.preview());
        fly(Vec3.ZERO);
        fly(new Vec3(2, 0, 0));
        assertEquals(east, flight.preview());
    }

    @Test
    void ambiguousHeadingOrLandingNeverPicksTheFirstInTheList() {
        var close = List.of(east, wolf(Chief.RANGER, 6.1, 0), west, south);
        fly(Vec3.ZERO);
        flight.fly(new Vec3(.4, 0, 0), close, true, List.of());
        assertNull(flight.preview());
        flight.clear();
        approach(east);
        flight.possess(east.feet(), close, "WAITING", List.of());
        assertNull(flight.target());
        hide(east.feet());
        assertEquals(east, flight.target());
        flight.clear();
        approach(east);
        flight.fly(east.feet(), close, true, List.of());
        assertNull(flight.preview());
        assertFalse(flight.armed());
    }

    @Test
    void aNearMissRequiresTheSameHeadingLastVisibleContactAndUnambiguousSoul() {
        Vec3 near = east.feet().add(0, 1.5, 0);
        for (Vec3[] trail : List.of(new Vec3[0], new Vec3[]{north.feet()},
                new Vec3[]{east.feet(), north.feet()})) {
            flight.clear();
            approach(east);
            fly(east.feet(), trail);
            hide(near);
            assertNull(flight.target());
        }
        flight.clear();
        approach(north);
        fly(east.feet(), east.feet());
        hide(near);
        assertNull(flight.target());
        flight.clear();
        approach(east);
        fly(east.feet(), east.feet());
        hide(near);
        assertEquals(east, flight.target());
    }

    @Test
    void simultaneousBurstCanCorroborateAVisibleArrivalButCannotTriggerAHover() {
        Vec3 near = east.feet().add(0, 1.5, 0);
        fly(Vec3.ZERO);
        flight.possess(near, pack, "WAITING", List.of(east.feet()));
        assertNull(flight.target());
        approach(east);
        fly(east.feet());
        flight.possess(near, pack, "WAITING", List.of(east.feet()));
        assertEquals(east, flight.target());
        Candidate passing = wolf(Chief.HOWLING, 6.5, 0);
        flight.possess(passing.feet().add(.6, 0, 0), List.of(east, passing), "WAITING", List.of());
        assertEquals(east, flight.target());
    }

    @Test
    void staleParticlesAndApproachesExpire() {
        approach(east);
        fly(new Vec3(.8, 0, 0), east.feet());
        for (int i = 0; i < 21; i++) fly(new Vec3(1 + i * .15, 0, 0));
        fly(east.feet());
        hide(east.feet().add(0, 1.1, 0));
        assertNull(flight.target());
        for (int i = 0; i < 7; i++) hide(Vec3.ZERO);
        assertFalse(flight.armed());
        hide(east.feet());
        assertNull(flight.target());
        approach(west);
        for (int i = 0; i < 12; i++) fly(west.feet().scale(.1));
        assertNull(flight.preview());
        assertFalse(flight.armed());
    }

    @Test
    void gapNeverDrawsOrTransfersAndOnlyTheSameUuidCanRecoverBriefly() {
        approach(east);
        hide(east.feet());
        for (int i = 0; i < 3; i++) {
            flight.possess(east.feet(), List.of(), "OCCLUDED", List.of());
            assertNull(flight.target());
        }
        hide(east.feet());
        assertEquals(east, flight.target());
        var replacement = wolf(east.type(), 6, 0);
        flight.possess(east.feet(), List.of(replacement), "REPLACED", List.of());
        assertNull(flight.target());
        assertFalse(flight.armed());
        approach(north);
        hide(north.feet());
        for (int i = 0; i < 4; i++) flight.possess(north.feet(), List.of(), "LABEL_GAP", List.of());
        hide(north.feet());
        assertNull(flight.target());
        assertNull(flight.lock());
    }
}
