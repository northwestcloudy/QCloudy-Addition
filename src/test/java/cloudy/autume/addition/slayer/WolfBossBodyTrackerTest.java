package cloudy.autume.addition.slayer;

import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

final class WolfBossBodyTrackerTest {
    private final WolfBossBodyTracker tracker = new WolfBossBodyTracker();
    private final UUID labelId = UUID.randomUUID();
    private final UUID bossId = UUID.randomUUID();
    private final UUID unrelatedId = UUID.randomUUID();
    private final WolfSlayerEvidence.BossLabel info =
            WolfSlayerEvidence.bossLabel("Sven Packmaster IV 200k❤");

    private WolfSlayerEvidence.Mark label(boolean visible) {
        return new WolfSlayerEvidence.Mark(labelId, 0, 2, 0, null, info, visible);
    }

    private static WolfBossBodyTracker.Body body(UUID id, double x, boolean visible, boolean add) {
        return new WolfBossBodyTracker.Body(id, x, 1.0, 0, visible, add);
    }

    @Test
    void visibleOwnedBodyNeedsTwoMatchingSamples() {
        var candidates = List.of(body(bossId, .2, true, false), body(unrelatedId, 3, true, false));
        tracker.observe(label(true), candidates, 1);
        assertNull(tracker.target(1));
        tracker.observe(label(true), candidates, 2);
        assertEquals(bossId, tracker.target(2));
        assertNull(tracker.target(TimeUnit.MILLISECONDS.toNanos(451)));
    }

    @Test
    void absentHiddenOrAmbiguousLabelDoesNotChooseABody() {
        var one = List.of(body(bossId, .2, true, false));
        for (int now = 1; now <= 3; now++) {
            tracker.observe(null, one, now);
            assertNull(tracker.target(now));
            tracker.observe(label(false), one, now);
            assertNull(tracker.target(now));
            tracker.observe(label(true), List.of(body(bossId, .2, false, false),
                    body(unrelatedId, .22, true, false)), now);
            assertNull(tracker.target(now));
        }
    }

    @Test
    void aKnownPupOrChiefIsNeverTheTintTarget() {
        var wolf = List.of(body(unrelatedId, .2, true, true));
        tracker.observe(label(true), wolf, 1);
        tracker.observe(label(true), wolf, 2);
        assertNull(tracker.target(2));
    }

    @Test
    void possessionOrLossDoesNotTransferTintToDifferentWolf() {
        var original = List.of(body(bossId, .2, true, false));
        var substitute = List.of(body(unrelatedId, .2, true, false));
        tracker.observe(label(true), original, 1);
        tracker.observe(label(true), original, 2);
        assertEquals(bossId, tracker.target(2));
        tracker.suspend();
        assertNull(tracker.target(3));
        tracker.observe(label(true), substitute, 4);
        tracker.observe(label(true), substitute, 5);
        assertNull(tracker.target(5));
        tracker.observe(label(true), original, 6);
        assertEquals(bossId, tracker.target(6));
        tracker.observe(label(true), original, 7);
        assertEquals(bossId, tracker.target(7));
        tracker.reset();
        tracker.observe(label(true), substitute, 8);
        assertNull(tracker.target(8));
        tracker.observe(label(true), substitute, 9);
        assertEquals(unrelatedId, tracker.target(9));
    }

    @Test
    void fabricAppliesWolfRenderStateMixinAndResetsItsFlag() {
        var state = new WolfRenderState();
        var access = assertInstanceOf(WolfBossTintAccess.class, state);
        assertFalse(access.qcloudy$hasBossTint());
        access.qcloudy$setBossTint(true);
        assertTrue(access.qcloudy$hasBossTint());
        access.qcloudy$setBossTint(false);
        assertFalse(access.qcloudy$hasBossTint());
        assertNotNull(WolfRenderer.class.getName());
    }
}
