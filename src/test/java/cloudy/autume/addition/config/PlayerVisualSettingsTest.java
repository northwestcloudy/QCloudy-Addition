package cloudy.autume.addition.config;

import cloudy.autume.addition.render.PlayerVisuals;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class PlayerVisualSettingsTest {
    @Test
    void featuresToggleIndependentlyAndKeepNameTagPreference() {
        ModConfig config = new ModConfig();
        config.hudStyle.showOwnNameTag = true;
        assertFalse(config.playerVisuals.modelEnabled);
        assertFalse(config.playerVisuals.viewEnabled);
        ConfigScreen.Feature.PLAYER_PROPORTIONS.toggle(config);
        assertTrue(config.playerVisuals.modelEnabled);
        assertFalse(config.playerVisuals.viewEnabled);
        ConfigScreen.Feature.FIRST_PERSON_VIEW.toggle(config);
        assertTrue(config.playerVisuals.viewEnabled);
        assertTrue(config.hudStyle.showOwnNameTag);
    }

    @Test
    void nameTagKeepsHorizontalAnchorAndFollowsBothScales() {
        var config = new PlayerVisualSettings();
        var vanilla = new Vec3(0.125, 2.0, 0.25);
        config.bodyPercent = 100;
        assertSame(vanilla, PlayerVisuals.nameTagAttachment(vanilla, 1.0f, config));
        config.bodyPercent = 50;
        config.headPercent = 75;
        var scaled = PlayerVisuals.nameTagAttachment(vanilla, 1.0f, config);
        assertEquals(vanilla.x, scaled.x);
        assertEquals(vanilla.z, scaled.z);
        assertEquals(2.0 - 14.0 * 0.9375 / 16.0, scaled.y, 1e-6);
    }
}
