package cloudy.autume.addition.slayer;

import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

final class WolfOutlineTest {
    private static WolfRenderState wolf() {
        var state = new WolfRenderState();
        state.boundingBoxWidth = .6f;
        state.boundingBoxHeight = .85f;
        state.eyeHeight = .68f;
        return state;
    }

    @Test
    void vanillaGlowLeavesCoatLightWetShadingAndHurtOverlayAlone() {
        for (String suffix : List.of("", "_angry", "_tame", "_baby", "_angry_baby", "_tame_baby")) {
            var state = wolf();
            var coat = Identifier.withDefaultNamespace("textures/entity/wolf/wolf_black" + suffix + ".png");
            state.texture = coat;
            state.wetShade = .4f;
            state.lightCoords = 17;
            state.hasRedOverlay = true;
            WolfOutline.applyIfClear(state, point -> true);
            assertSame(coat, state.texture);
            assertEquals(.4f, state.wetShade);
            assertEquals(17, state.lightCoords);
            assertTrue(state.hasRedOverlay);
            assertTrue(state.appearsGlowing());
            assertEquals(0xFF24FFFF, state.outlineColor);
        }
    }

    @Test
    void invisibleFullyAndPartlyOccludedWolvesDoNotGainAnOutline() {
        var state = wolf();
        state.isInvisible = true;
        WolfOutline.applyIfClear(state, p -> fail("no ray cast for an invisible body"));
        assertFalse(state.appearsGlowing());
        state.isInvisible = false;
        WolfOutline.applyIfClear(state, p -> false);
        assertFalse(state.appearsGlowing());
        WolfOutline.applyIfClear(state, p -> p.x < .3 || p.y > .2);
        assertFalse(state.appearsGlowing());
        WolfOutline.applyIfClear(state, p -> p.y < .75);
        assertFalse(state.appearsGlowing());
        state.outlineColor = 0xFF123456;
        WolfOutline.applyIfClear(state, p -> false);
        assertEquals(0xFF123456, state.outlineColor);
    }

    @Test
    void reusedStateCannotCarryPossessionIntoTheBossOrAnUnselectedWolf() {
        var tint = assertInstanceOf(WolfBossTintAccess.class, new WolfRenderState());
        tint.qcloudy$setBossTint(true, true, 7);
        assertTrue(tint.qcloudy$isHost());
        assertEquals(7, tint.qcloudy$p2Token());
        tint.qcloudy$setBossTint(true, true, 0);
        assertTrue(tint.qcloudy$isHost(), "P1 also brightens the host without P2 diagnostics");
        assertEquals(0, tint.qcloudy$p2Token());
        tint.qcloudy$setBossTint(true);
        assertTrue(tint.qcloudy$hasBossTint());
        assertFalse(tint.qcloudy$isHost());
        assertEquals(0, tint.qcloudy$p2Token());
        tint.qcloudy$setBossTint(true, true, -1);
        assertEquals(-1, tint.qcloudy$p2Token());
        tint.qcloudy$setBossTint(false);
        assertFalse(tint.qcloudy$hasBossTint());
        assertFalse(tint.qcloudy$isHost());
        assertEquals(0, tint.qcloudy$p2Token());
    }
}
