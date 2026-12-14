package cloudy.autume.addition.slayer;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static cloudy.autume.addition.slayer.SvenP2Solver.*;
import static cloudy.autume.addition.slayer.WolfSlayerEvidence.*;
import static org.junit.jupiter.api.Assertions.*;

/** Simulated public movement and cues. No hidden entity position is an input. */
class SvenP2TimingTest {
    private final SvenP2Solver solver = new SvenP2Solver();
    private final BossLabel hp = bossLabel("Packmaster Soul 35M/60M❤");
    private final Vec3 away = new Vec3(-5, 72, 0);
    private final List<Candidate> wolves = Stream.of(Chief.values()).map(type -> {
        Vec3 p = new Vec3(type.ordinal() * 5, 70, 0);
        return new Candidate(type, UUID.randomUUID(), p, p.add(0, 1.5, 0));
    }).toList();

    private Candidate move(Candidate wolf, double x) {
        return new Candidate(wolf.type(), wolf.id(), wolf.feet().add(x, 0, 0), wolf.name().add(x, 0, 0));
    }

    private List<Vec3> anger(Candidate wolf) {
        return List.of(wolf.feet().add(0, .5, 0));
    }

    private void open() {
        solver.clear();
        solver.update(hp, away, true, false, wolves, List.of());
        assertNull(solver.target());
    }

    private void tick(Candidate wolf, boolean particle) {
        solver.withoutName(hp, null, null, List.of(wolf), List.of(),
                particle ? anger(wolf) : List.of(), List.of());
    }

    private void effects(List<Vec3> souls, List<Vec3> anger) {
        solver.withoutName(hp, null, null, wolves, souls, anger, List.of());
    }

    @Test
    void stationaryChiefCanUseOneSoulWithItsOwnAngerOnTheFirstSufficientTick() {
        for (var wolf : wolves) {
            for (int offset : List.of(-1, 0, 1)) {
                open();
                if (offset == -1) effects(List.of(), anger(wolf));
                if (offset == 1) effects(anger(wolf), List.of());
                assertNull(solver.target());
                effects(offset == 1 ? List.of() : anger(wolf), offset == -1 ? List.of() : anger(wolf));
                assertEquals(wolf, solver.target());
                assertEquals(Evidence.SOUL_ASSIST, solver.evidence());
            }
            open();
            effects(anger(wolf), List.of());
            effects(List.of(), List.of());
            assertNull(solver.target());
            effects(anger(wolf), List.of());
            assertEquals(wolf, solver.target());
        }
    }

    @Test
    void alternatingOrRepeatedAngerCannotChooseAHostOrBlockOtherChiefs() {
        for (var a : wolves) {
            var b = wolves.get((a.type().ordinal() + 1) % 4);
            open();
            effects(List.of(), anger(a));
            effects(List.of(), anger(b));
            effects(List.of(), anger(b));
            assertNull(solver.target());
            assertEquals("CONFLICT", solver.reason());
            effects(List.of(b.feet(), b.feet()), List.of());
            assertEquals(b, solver.target());
            open();
            effects(List.of(), anger(a));
            effects(anger(b), anger(a));
            assertNull(solver.target());
            effects(List.of(), anger(b));
            assertEquals(b, solver.target());
            open();
            effects(List.of(), anger(a));
            effects(List.of(), anger(a));
            assertNull(solver.target());
            assertEquals("ANGER_ONLY", solver.reason());
            effects(anger(b), List.of());
            assertNull(solver.target());
            effects(anger(b), List.of());
            assertEquals(b, solver.target());
        }
    }

    @Test
    void equalStrengthPulsesCannotBounceTheSelectionOrPreventTheNextPossession() {
        for (var a : wolves) {
            var b = wolves.get((a.type().ordinal() + 1) % 4);
            open();
            effects(List.of(a.feet(), a.feet()), List.of());
            for (int i = 0; i < 20; i++) {
                var source = i % 2 == 0 ? b : a;
                effects(List.of(source.feet(), source.feet()), List.of());
                assertEquals(a, solver.target());
            }
            solver.update(hp, null, false, true, wolves, List.of());
            effects(List.of(b.feet(), b.feet()), List.of());
            assertEquals(b, solver.target());
        }
    }

    @Test
    void sharedStaleAndReplacedSignalsNeverCorroborateEachOther() {
        var a = wolves.getFirst();
        open();
        var close = List.of(a, move(wolves.get(1), -4), wolves.get(2), wolves.get(3));
        solver.withoutName(hp, null, null, close, anger(a), List.of(), List.of());
        effects(anger(a), List.of());
        assertNull(solver.target());
        open();
        effects(anger(a), List.of());
        for (int i = 0; i < 2; i++) effects(List.of(), List.of());
        effects(anger(a), List.of());
        assertNull(solver.target());
        var replacement = new Candidate(a.type(), UUID.randomUUID(), a.feet(), a.name());
        solver.withoutName(hp, null, null, List.of(replacement, wolves.get(1), wolves.get(2), wolves.get(3)),
                List.of(), anger(replacement), List.of());
        assertNull(solver.target());
    }

    @Test
    void repeatedAngerAloneNeverSelectsEvenOneStationaryChief() {
        for (Candidate wolf : wolves) {
            open();
            var point = anger(wolf).getFirst();
            solver.withoutName(hp, null, null, wolves, List.of(), List.of(point, point, point), List.of());
            assertNull(solver.target());
            solver.withoutName(hp, null, null, wolves, List.of(), List.of(), List.of());
            for (int tick = 0; tick < 51; tick++) {
                effects(List.of(), anger(wolf));
                assertNull(solver.target());
            }
            var other = wolves.get((wolf.type().ordinal() + 1) % 4);
            solver.withoutName(hp, null, null, wolves, List.of(), List.of(point, other.feet()), List.of());
            assertNull(solver.target());
            assertNull(solver.lock());
        }
    }

    @Test
    void repeatedAngerCannotBridgeAWorldPhaseOrCandidateGap() {
        Candidate a = wolves.getFirst();
        open();
        solver.withoutName(hp, null, null, wolves, List.of(), anger(a), List.of());
        solver.withoutName(hp, null, null, wolves.subList(0, 3), List.of(), anger(a), List.of());
        assertNull(solver.target());
        solver.withoutName(hp, null, null, wolves, List.of(), anger(a), List.of());
        assertNull(solver.target());
        for (int n = 0; n < 8; n++) solver.withoutName(hp, null, null, wolves, List.of(), List.of(), List.of());
        solver.withoutName(hp, null, null, wolves, List.of(), anger(a), List.of());
        assertNull(solver.target());
        solver.update(hp, null, false, true, wolves, List.of());
        solver.withoutName(hp, null, null, wolves, List.of(), anger(a), List.of());
        assertNull(solver.target());
        solver.clear();
        solver.withoutName(hp, null, null, wolves, List.of(), anger(a), List.of());
        assertNull(solver.target());
    }

    @Test
    void aStrongerIndependentSignalCorrectsTentativeStationaryTarget() {
        open();
        var a = wolves.getFirst();
        var b = wolves.getLast();
        effects(anger(a), anger(a));
        assertEquals(a, solver.target());
        solver.withoutName(hp, null, null, wolves, List.of(b.feet(), b.feet()), List.of(), List.of());
        assertEquals(b, solver.target());
        assertEquals(Evidence.SOUL, solver.evidence());
    }

    @Test
    void eventOriginBeatsLooseParticlesOnTheSameTickAndDoesNotBounce() {
        for (var a : wolves) {
            var b = wolves.get((a.type().ordinal() + 1) % 4);
            open();
            effects(List.of(a.feet(), a.feet()), List.of());
            assertEquals(a, solver.target());
            for (int i = 0; i < 10; i++) {
                var source = i % 2 == 0 ? b : a;
                solver.withoutName(hp, null, null, wolves, List.of(a.feet(), a.feet()), List.of(), List.of(),
                        "WAITING", List.of(source.feet()));
                assertEquals(b, solver.target());
                assertEquals(Evidence.SOUL_BURST, solver.evidence());
            }
            open();
            solver.withoutName(hp, null, null, wolves, List.of(a.feet(), b.feet()), List.of(), List.of(),
                    "WAITING", List.of(a.feet(), b.feet()));
            assertNull(solver.target());
            assertEquals("CONFLICT", solver.reason());
        }
    }

    @Test
    void allFourCanLandOnFirstHiddenSampleEvenAtHealthTransition() {
        for (var wolf : wolves) {
            for (var previous : List.of(hp, bossLabel("Packmaster Soul 43M/60M❤"))) {
                solver.clear();
                solver.update(previous, away, true, false, wolves, List.of());
                Candidate moved = move(wolf, .65);
                tick(moved, true);
                assertEquals(moved, solver.target());
                assertEquals(Evidence.MOTION_ANGRY, solver.evidence());
                for (int i = 0; i < 60; i++) tick(moved, false);
                assertEquals(moved, solver.target());
            }
        }
    }

    @Test
    void cueCanLeadOrTrailByOneButNotTwoTicks() {
        for (var wolf : wolves) {
            Candidate moved = move(wolf, .65);
            open();
            tick(wolf, true);
            assertNull(solver.target());
            tick(moved, false);
            assertEquals(moved, solver.target());
            open();
            tick(moved, false);
            assertNull(solver.target());
            tick(moved, true);
            assertEquals(moved, solver.target());
            open();
            tick(wolf, true);
            tick(wolf, false);
            tick(moved, false);
            assertNull(solver.target());
            open();
            tick(moved, false);
            tick(moved, false);
            tick(moved, true);
            assertNull(solver.target());
        }
    }

    @Test
    void linearInterpolationUsesFirstSufficientSampleWithoutAddingUpPatrols() {
        for (var wolf : wolves) {
            for (int cue = 1; cue <= 3; cue++) {
                open();
                for (int t = 1; t <= 3; t++) {
                    Candidate here = move(wolf, t * .3);
                    tick(here, t == cue);
                    assertEquals(t >= Math.max(cue, 2) ? here : null, solver.target());
                }
            }
            open();
            solver.update(hp, away, true, false, List.of(move(wolf, .25)), List.of());
            for (int n = 2; n < 10; n++) {
                tick(move(wolf, .25 * n), true);
                assertNull(solver.target());
            }
            open();
            tick(move(wolf, .3), true);
            tick(wolf, false);
            assertNull(solver.target());
        }
    }

    @Test
    void anAlreadyRunningChiefRequiresAnEffectOnConsecutiveSamples() {
        Candidate wolf = wolves.getFirst();
        open();
        solver.update(hp, away, true, false, List.of(move(wolf, .5)), List.of());
        tick(move(wolf, 1), true);
        assertNull(solver.target());
        tick(move(wolf, 1.5), true);
        assertEquals(move(wolf, 1.5), solver.target());
        assertEquals(Evidence.MOTION_ANGRY, solver.evidence());
    }

    @Test
    void accelerationAtFiftyPercentBoundaryIsNotLostToRounding() {
        for (Candidate wolf : wolves) {
            open();
            solver.update(hp, away, true, false, List.of(move(wolf, .3)), List.of());
            Candidate jump = move(wolf, .75);
            tick(jump, true);
            assertEquals(jump, solver.target());
        }
    }

    @Test
    void briefMetadataGapDoesNotTransferTheOldLockToAnotherUuid() {
        var a = wolves.getFirst();
        open();
        solver.withoutName(hp, null, null, wolves, List.of(a.feet(), a.feet()), List.of());
        solver.withoutName(hp, null, null, List.of(), List.of(), List.of(), List.of(), "LABEL_GAP");
        assertNull(solver.target());
        tick(new Candidate(a.type(), UUID.randomUUID(), a.feet(), a.name()), false);
        assertNull(solver.lock());
        tick(a, false);
        assertNull(solver.target());
    }

    @Test
    void noCarryAcrossInjuryReplacedEntityVulnerableOrVisibilityGap() {
        var wolf = wolves.getFirst();
        var moved = move(wolf, .65);
        open();
        tick(new Candidate(wolf.type(), wolf.id(), moved.feet(), moved.name(), true), true);
        assertNull(solver.target());
        tick(wolf, true);
        assertNull(solver.target());
        open();
        tick(wolf, true);
        tick(new Candidate(wolf.type(), UUID.randomUUID(), moved.feet(), moved.name()), false);
        assertNull(solver.target());
        open();
        tick(wolf, true);
        solver.update(hp, away, false, true, wolves, List.of());
        tick(moved, false);
        assertNull(solver.target());
        open();
        tick(wolf, true);
        solver.withoutName(hp, null, null, List.of(), List.of(), List.of());
        tick(moved, false);
        assertNull(solver.target());
    }

    @Test
    void strongSignalsWinOverIncidentalMotionInEitherOrder() {
        var a = wolves.getFirst();
        var b = move(wolves.get(1), .7);
        for (var pack : List.of(List.of(a, b), List.of(b, a))) {
            open();
            solver.withoutName(hp, null, null, pack, List.of(a.feet(), a.feet()), anger(b), List.of());
            assertEquals(a, solver.target());
            solver.withoutName(hp, null, null, wolves, List.of(), anger(wolves.get(1)), List.of());
            assertEquals(a, solver.target());
            assertEquals(Evidence.SOUL, solver.evidence());
        }
        open();
        tick(b, true);
        solver.withoutName(hp, null, null, List.of(a, b), List.of(a.feet(), a.feet()), List.of());
        assertEquals(a, solver.target());
    }

    @Test
    void sharedParticleCannotSelectOneWolfAndTwoSimultaneousBurstsConflict() {
        var a = move(wolves.getFirst(), .65);
        var b = move(wolves.get(1), .65);
        open();
        solver.withoutName(hp, null, null, List.of(a,b), List.of(), List.of(a.feet(), b.feet()), List.of());
        assertNull(solver.target());
        assertEquals("CONFLICT", solver.reason());
        open();
        solver.withoutName(hp, null, null, List.of(a,move(b,-4)), List.of(), anger(a), List.of());
        assertNull(solver.target());
    }

    @Test
    void onlyConfirmedShortGapsCanResumeAndNeverRenderWhileMissing() {
        var wolf = wolves.getFirst();
        for (String why : List.of("LABEL_GAP", "OCCLUDED", "STUNNED", "HIDDEN", "REPLACED", "RANGE")) {
            for (int gap : List.of(1, 3, 4)) {
                open();
                solver.withoutName(hp, null, null, wolves, List.of(wolf.feet(), wolf.feet()), List.of());
                for (int i = 0; i < gap; i++) {
                    solver.withoutName(hp, null, null, List.of(), List.of(), List.of(), List.of(), why);
                    assertNull(solver.target());
                    assertEquals(Evidence.NONE, solver.evidence());
                }
                tick(wolf, false);
                boolean resume = gap <= 3 && (why.equals("LABEL_GAP") || why.equals("OCCLUDED"));
                assertEquals(resume ? wolf : null, solver.target());
            }
        }
    }

    @Test
    void parkedNameCannotWinAfterDisappearingAndCannotBlockIndependentCues() {
        var a = wolves.getFirst();
        var b = wolves.get(1);
        solver.update(hp, a.name(), true, false, wolves, List.of());
        solver.withoutName(hp, null, null, wolves, List.of(), List.of());
        solver.update(hp, a.name(), false, false, wolves, List.of());
        assertNull(solver.target());
        solver.update(hp, a.name(), false, false, wolves, List.of(b.feet(), b.feet()));
        assertEquals(b, solver.target());
        solver.update(hp, a.name(), false, false, wolves, List.of());
        assertEquals(b, solver.target());
    }

    @Test
    void localizedTeleportCanPrecedeOrFollowALongJump() {
        var wolf = wolves.getLast();
        var landed = move(wolf, 3.5);
        for (int cue : List.of(1, 2, 3)) {
            open();
            for (int i = 1; i <= 3; i++) {
                var current = i == 1 ? wolf : landed;
                solver.withoutName(hp, null, null, List.of(current), List.of(),
                        i == cue ? List.of(new Cue(Chief.EXPLOSIVE, current.feet())) : List.of());
                assertEquals(i >= Math.max(2, cue) ? landed : null, solver.target());
            }
        }
        open();
        solver.withoutName(hp, null, null, List.of(landed), List.of(),
                List.of(new Cue(Chief.EXPLOSIVE, away)));
        assertNull(solver.target());
    }
}
