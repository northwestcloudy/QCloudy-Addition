package cloudy.autume.addition.slayer;

import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

final class SvenP2TintTest {
    private static final String WOLF = "textures/entity/wolf/wolf";

    @Test
    void lightCoatKeepsFaceAgeAndHurtOverlayWithoutAddingGlow() {
        for (String suffix : List.of("", "_angry", "_tame", "_baby", "_angry_baby", "_tame_baby")) {
            var state = new WolfRenderState();
            state.texture = Identifier.withDefaultNamespace(WOLF + "_black" + suffix + ".png");
            state.hasRedOverlay = true;
            SvenP2Tint.brighten(state);
            assertEquals(Identifier.withDefaultNamespace(WOLF + "_snowy" + suffix + ".png"), state.texture);
            assertEquals(LightCoordsUtil.FULL_BRIGHT, state.lightCoords);
            assertTrue(state.hasRedOverlay);
            assertFalse(state.appearsGlowing());
        }
    }

    @Test
    void invisibleBodiesAreUntouchedAndLightOrCustomCoatsKeepTheirTexture() {
        var state = new WolfRenderState();
        state.isInvisible = true;
        state.lightCoords = 17;
        Identifier black = Identifier.withDefaultNamespace(WOLF + "_black.png");
        state.texture = black;
        SvenP2Tint.brighten(state);
        assertSame(black, state.texture);
        assertEquals(17, state.lightCoords);

        state.isInvisible = false;
        for (Identifier texture : List.of(Identifier.withDefaultNamespace(WOLF + ".png"),
                Identifier.withDefaultNamespace(WOLF + "_black_custom.png"),
                Identifier.fromNamespaceAndPath("example", WOLF + "_black.png"))) {
            state.texture = texture;
            SvenP2Tint.brighten(state);
            assertSame(texture, state.texture);
        }
    }

    @Test
    void reusedStateCannotCarryPossessionIntoTheBossOrAnUnselectedWolf() {
        var tint = assertInstanceOf(WolfBossTintAccess.class, new WolfRenderState());
        tint.qcloudy$setBossTint(true, 7);
        assertEquals(7, tint.qcloudy$p2Token());
        tint.qcloudy$setBossTint(true);
        assertTrue(tint.qcloudy$hasBossTint());
        assertEquals(0, tint.qcloudy$p2Token());
        tint.qcloudy$setBossTint(true, -1);
        assertEquals(-1, tint.qcloudy$p2Token());
        tint.qcloudy$setBossTint(false);
        assertFalse(tint.qcloudy$hasBossTint());
        assertEquals(0, tint.qcloudy$p2Token());
    }
}
