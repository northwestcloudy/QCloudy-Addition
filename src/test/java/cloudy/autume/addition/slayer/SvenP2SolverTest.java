package cloudy.autume.addition.slayer;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static cloudy.autume.addition.slayer.SvenP2Solver.*;
import static cloudy.autume.addition.slayer.WolfSlayerEvidence.*;
import static org.junit.jupiter.api.Assertions.*;

/** Synthetic visible nameplates and particles. No hidden Boss locations or server recordings. */
final class SvenP2SolverTest {
    private final SvenP2Solver solver = new SvenP2Solver();
    private final BossLabel p2 = bossLabel("§7[Lv353] §c☠ Packmaster Soul 37.5M/60M❤");
    private final List<Candidate> pack = Stream.of(Chief.values()).map(type -> {
        Vec3 feet = new Vec3(4 * (type.ordinal() + 1), 70, 0);
        return new Candidate(type, UUID.randomUUID(), feet, feet.add(0, 1.5, 0));
    }).toList();
    private final Vec3 away = new Vec3(0, 72, 0);

    @Test
    void allFourChiefLabelsAndStunMarkers() {
        assertEquals(Chief.WARRIOR, chief("§c☠ Warrior Wolf"));
        assertEquals(Chief.RANGER, chief("[Lv356]  ♧ ☠ Ranger Wolf 8M/8M❤"));
        assertEquals(Chief.EXPLOSIVE, chief("[Lv356] \uE222 ☠ Explosive Wolf 6.8M/8M❤"));
        assertNull(chief("[Lv353] ♧ ☠ Howling Wolf 0/8M❤"));
        assertEquals(Chief.RANGER, chief("Ranger Wolf 8M❤"));
        assertEquals(Chief.HOWLING, chief("§7[Lv353] §c☠ Howling Wolf 872k/8M❤"));
        assertEquals(Chief.EXPLOSIVE, chief("☠ [Lv353] Explosive Wolf"));
        for (String line : List.of("Sven Pup", "Alpha Chief", "Warrior Wolf Stunned (2s)",
                "Howling Wolf 0/8M❤", "Pet's Ranger Wolf", "Explosive Wolfhound")) assertNull(chief(line));
    }

    @Test
    void firstUniqueTickOfEveryRoundWithoutWaitingForParticlesOrAnAttack() {
        for (Candidate wolf : pack) {
            solver.update(p2, away, true, false, pack, List.of());
            assertNull(solver.target());
            for (int i = 0; i < wolf.type().ordinal() + 1; i++) {
                solver.update(p2, away.add(i * .5, 0, 0), false, false, pack, List.of());
                assertNull(solver.target(), "travelling");
            }
            solver.update(p2, wolf.name().add(.35, .45, 0), false, false, pack, List.of());
            assertEquals(wolf, solver.target(), "first landing tick " + wolf.type());
            solver.update(p2, wolf.name(), false, true, pack, List.of());
            assertNull(solver.target());
        }
    }

    @Test
    void directSwitchAndSeparationNeverReuseAnOldTarget() {
        for (Candidate wolf : pack) {
            solver.update(p2, wolf.name().add(0, 0, .9), false, false, pack, List.of());
            assertEquals(wolf, solver.target());
        }
        solver.update(p2, away, false, false, pack, List.of());
        assertNull(solver.target());
    }

    @Test
    void staleOverlapNeedsNewEvidenceAndParticlesNeverChooseAnUnrelatedHost() {
        Candidate first = pack.getFirst();
        var pair = List.of(first.feet(), first.feet().add(0, 1, 0));
        solver.update(p2, first.name(), true, false, pack, pair);
        assertNull(solver.target());
        solver.update(p2, first.name(), false, false, pack, List.of());
        assertNull(solver.target());
        solver.update(p2, first.name(), false, false, pack, List.of(first.feet()));
        assertNull(solver.target());
        solver.update(p2, first.name(), false, false, pack, pair);
        assertEquals(first, solver.target());
        solver.update(p2, away, false, false, pack, pair);
        assertNull(solver.target());
    }

    @Test
    void hpBoundariesWrongQuestMissingEvidenceAndP3ClearImmediately() {
        Vec3 at = pack.getFirst().name();
        for (String hp : List.of("40M", "39,000,000", "20.001M", "20001k")) {
            solver.update(bossLabel("Sven Packmaster V " + hp + "❤"), at, false, false, pack, List.of());
            assertEquals(pack.getFirst(), solver.target());
        }
        for (String name : List.of("Packmaster Soul 20M/60M❤", "Packmaster Soul 19M❤",
                "Packmaster Soul 40.1M❤", "Sven Packmaster IV 30M❤", "Packmaster Soul", "unknown")) {
            solver.update(p2, at, false, false, pack, List.of());
            assertNotNull(solver.target());
            solver.update(bossLabel(name), at, false, false, pack, List.of());
            assertNull(solver.target(), name);
        }
    }

    @Test
    void vulnerableTimerVisibleBossAndClearAllRemoveTheTint() {
        assertTrue(vulnerable("§eVulnerable (5s) Protected (80%) 03:49"));
        assertTrue(vulnerable("Vulnerable (2s) 1 03:18"));
        assertFalse(vulnerable("Invulnerable"));
        assertFalse(vulnerable("03:58"));
        for (int i = 0; i < 3; i++) {
            var wolf = pack.get(i);
            solver.update(p2, wolf.name(), false, false, pack, List.of());
            assertEquals(wolf, solver.target());
            if (i == 0) solver.update(p2, wolf.name(), true, false, pack, List.of());
            if (i == 1) solver.update(p2, wolf.name(), false, true, pack, List.of());
            if (i == 2) solver.clear();
            assertNull(solver.target());
        }
    }

    @Test
    void hiddenRemovedMismatchedOrAmbiguousChiefCannotBeChosen() {
        var first = pack.getFirst();
        Vec3 name = first.name();
        var second = new Candidate(Chief.RANGER, UUID.randomUUID(), first.feet(), name);
        var stale = new Candidate(first.type(), first.id(), first.feet(), away);
        solver.update(p2, name, false, false, pack, List.of());
        assertNotNull(solver.target());
        solver.update(p2, name, false, false, List.of(), List.of());
        assertNull(solver.target());
        solver.update(p2, name, false, false, List.of(first, second), List.of());
        assertNull(solver.target());
        solver.update(p2, name, false, false, List.of(stale), List.of());
        assertNull(solver.target());
        solver.update(p2, name.add(0, 5, 0), false, false, pack, List.of());
        assertNull(solver.target());
        solver.update(p2, null, false, false, pack, List.of());
        assertNull(solver.target());
    }
}
