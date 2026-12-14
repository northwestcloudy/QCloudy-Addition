package cloudy.autume.addition.slayer;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static cloudy.autume.addition.slayer.SvenP2Solver.*;
import static cloudy.autume.addition.slayer.WolfSlayerEvidence.*;
import static org.junit.jupiter.api.Assertions.*;

/** Public cues for a pre-bound pack. No hidden boss position is supplied. */
final class SvenP2NoNameTest {
    private final SvenP2Solver solver = new SvenP2Solver();
    private final BossLabel p2 = bossLabel("Packmaster Soul 35M/60M❤");
    private final Vec3 start = new Vec3(-4, 73, 0);
    private final List<Candidate> wolves = Stream.of(Chief.values()).map(type -> {
        var feet = new Vec3(type.ordinal() * 5, 71, 0);
        return new Candidate(type, UUID.randomUUID(), feet, feet.add(0, 1.5, 0));
    }).toList();

    private static List<Vec3> pair(Candidate wolf) {
        return List.of(wolf.feet().add(.2, .4, .1), wolf.feet().add(-.2, .6, .1));
    }

    private void sample(List<Candidate> pack, List<Vec3> souls) {
        solver.withoutName(p2, null, null, pack, souls, List.of());
    }

    @Test
    void everyChiefLandsAtOnceWithOnlyOnePairThenSurvivesGaps() {
        for (Candidate wolf : wolves) {
            sample(wolves, List.of());
            assertNull(solver.target());
            sample(wolves, pair(wolf));
            assertEquals(wolf, solver.target());
            assertEquals(Evidence.SOUL, solver.evidence());
            for (int i = 0; i < 40; i++) sample(wolves, List.of());
            assertEquals(wolf, solver.target());
            solver.update(p2, null, true, false, wolves, List.of());
            assertNull(solver.target());
        }
    }

    @Test
    void boundOwnerMustMoveOntoOneWolf() {
        var wolf = wolves.getFirst();
        solver.withoutName(p2, start, start, wolves, List.of(), List.of());
        assertNull(solver.target());
        solver.withoutName(p2, wolf.name(), wolf.name(), wolves, List.of(), List.of());
        assertNull(solver.target());
        solver.withoutName(p2, start, wolf.name(), wolves, List.of(), List.of());
        assertEquals(wolf, solver.target());
        assertEquals(Evidence.OWNER, solver.evidence());
    }

    @Test
    void nameCanDisappearAfterLandingAndNextRoundCanChooseAnotherWolf() {
        var wolf = wolves.getFirst();
        solver.update(p2, wolf.name(), false, false, wolves, List.of());
        sample(wolves, List.of());
        assertEquals(wolf, solver.target());
        solver.update(p2, null, false, true, wolves, pair(wolf));
        sample(wolves, List.of());
        assertNull(solver.target());
        sample(wolves, pair(wolves.getLast()));
        assertEquals(wolves.getLast(), solver.target());
        solver.clear();
        sample(wolves, List.of());
        assertNull(solver.target());
    }

    @Test
    void missingHealthP1AndP3DoNotInferPhaseFromParticles() {
        for (var hp : List.of("Packmaster Soul", "Packmaster Soul 43M❤", "Packmaster Soul 20M❤")) {
            sample(wolves, pair(wolves.getFirst()));
            solver.withoutName(bossLabel(hp), start, wolves.getFirst().name(), wolves, pair(wolves.getFirst()), List.of());
            assertNull(solver.target());
        }
    }

    @Test
    void oneParticleMovementAloneAndUnrelatedSoundsCannotPickAHost() {
        var wolf = wolves.getFirst();
        sample(wolves, List.of(wolf.feet()));
        assertNull(solver.target());
        var moved = new Candidate(wolf.type(), wolf.id(), wolf.feet().add(1,0,0), wolf.name().add(1,0,0));
        solver.withoutName(p2, null, null, List.of(moved), List.of(),
                List.of(new Cue(Chief.HOWLING, moved.feet())));
        assertNull(solver.target());
        sample(wolves, List.of(wolf.feet()));
        assertEquals(wolf, solver.target());
        assertEquals(Evidence.MOTION_SOUL, solver.evidence());
    }

    @Test
    void hiddenOrReplacedBodyCannotInheritAndAmbiguousCuesClear() {
        var wolf = wolves.getFirst();
        sample(wolves, pair(wolf));
        sample(List.of(), pair(wolf));
        assertNull(solver.target());
        sample(wolves, pair(wolf));
        var other = new Candidate(wolf.type(), UUID.randomUUID(), wolf.feet(), wolf.name());
        sample(List.of(other), List.of());
        assertNull(solver.target());
        sample(wolves, pair(wolf));
        sample(wolves, Stream.concat(pair(wolf).stream(), pair(wolves.getLast()).stream()).toList());
        assertNull(solver.target());
        solver.withoutName(p2, start, wolf.name(), wolves, pair(wolves.getLast()), List.of());
        assertNull(solver.target());
    }

    @Test
    void localizedSkillCuesOnlyApplyToTheirOwnChiefAndRound() {
        var ranger = wolves.get(1);
        var howl = wolves.get(2);
        var spit = new Cue(Chief.RANGER, ranger.feet());
        solver.withoutName(p2, null, null, wolves, List.of(),
                List.of(spit, spit, new Cue(Chief.HOWLING, start)));
        assertNull(solver.target());
        solver.withoutName(p2, null, null, wolves, List.of(), List.of(spit));
        assertEquals(ranger, solver.target());
        assertEquals(Evidence.SOUND, solver.evidence());
        solver.clear();
        solver.withoutName(p2, null, null, wolves, List.of(), List.of(spit));
        assertNull(solver.target());
        solver.withoutName(p2, null, null, wolves, List.of(), List.of(new Cue(Chief.HOWLING, howl.feet())));
        assertEquals(howl, solver.target());
    }

    @Test
    void splitSoulPairIsStrongOnlyOnAdjacentSamplesAndCannotBridgeRivalsOrAChangedWolf() {
        var wolf = wolves.getFirst();
        var single = List.of(wolf.feet());
        sample(wolves, single);
        assertNull(solver.target());
        sample(wolves, single);
        assertEquals(wolf, solver.target());
        assertEquals(Evidence.SOUL, solver.evidence());
        solver.clear();
        sample(wolves, single);
        sample(wolves, List.of());
        sample(wolves, single);
        assertEquals(Evidence.SOUL_ASSIST, solver.evidence());
        solver.clear();
        sample(wolves, single);
        sample(wolves, List.of());
        sample(wolves, List.of());
        sample(wolves, single);
        assertNull(solver.target());
        sample(wolves, List.of(wolves.getLast().feet()));
        assertNull(solver.target());
        sample(wolves, single);
        assertNull(solver.target());
        var other = new Candidate(wolf.type(), UUID.randomUUID(), wolf.feet(), wolf.name());
        sample(List.of(other), single);
        assertNull(solver.target());
    }

    @Test
    void angryParticlesNeedCorroboratingMovementAndNeverCrossRounds() {
        var wolf = wolves.getFirst();
        solver.withoutName(p2, null, null, wolves, List.of(), pair(wolf), List.of());
        assertNull(solver.target());
        var moved = new Candidate(wolf.type(), wolf.id(), wolf.feet().add(.65, 0, 0), wolf.name().add(.65, 0, 0));
        solver.withoutName(p2, null, null, List.of(moved), List.of(), List.of(moved.name()), List.of());
        assertEquals(moved, solver.target());
        assertEquals(Evidence.MOTION_ANGRY, solver.evidence());
        solver.clear();
        solver.withoutName(p2, null, null, wolves, List.of(), List.of(wolf.name()), List.of());
        assertNull(solver.target());
    }
}
