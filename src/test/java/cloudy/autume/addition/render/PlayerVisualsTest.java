package cloudy.autume.addition.render;

import cloudy.autume.addition.config.PlayerVisualSettings;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

final class PlayerVisualsTest {
    @Test
    void restoringItemSizeKeepsTheScaledGripAndOriginalOuterScale() {
        var config = new PlayerVisualSettings();
        for (int percent : new int[]{5, 35, 45, 65, 100}) {
            config.bodyPercent = percent;
            float body = percent / 100f;
            var poses = new PoseStack();
            poses.scale(0.9375f, 0.9375f, 0.9375f);
            poses.scale(body, body, body);
            poses.translate(0.1f, 0.6f, -0.3f);
            var matrix = poses.last().pose();
            config.scaleHeldItems = true;
            PlayerVisuals.restoreHeldItemSize(poses, config);
            assertEquals(0.9375f * body, matrix.m11(), 1e-6);
            config.scaleHeldItems = false;
            PlayerVisuals.restoreHeldItemSize(poses, config);
            assertEquals(0.9375f, matrix.m11(), 1e-6);
            assertEquals(0.9375f * body * 0.6f, matrix.m31(), 1e-6);
            assertEquals(-0.9375f * body * 0.3f, matrix.m32(), 1e-6);
        }
    }

    @Test
    void crouchingNameTagKeepsVanillaClearanceAtTheScaledHead() {
        var config = new PlayerVisualSettings();
        var anchor = new Vec3(0.2, 1.5, -0.1);
        config.bodyPercent = 100;
        assertSame(anchor, PlayerVisuals.nameTagAttachment(anchor, 1.0f, config, true));
        config.bodyPercent = 45;
        config.headPercent = 75;
        double heightLost = (24.0 - 4.2) * 0.55 + 8.0 * 0.25;
        var adjusted = PlayerVisuals.nameTagAttachment(anchor, 1.25f, config, true);
        assertEquals(anchor.y - heightLost * 0.9375 / 16.0 * 1.25, adjusted.y, 1e-6);
        assertEquals(anchor.x, adjusted.x);
        assertEquals(anchor.z, adjusted.z);
    }
}
