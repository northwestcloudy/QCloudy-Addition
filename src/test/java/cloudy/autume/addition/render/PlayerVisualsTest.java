package cloudy.autume.addition.render;

import cloudy.autume.addition.config.PlayerVisualSettings;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

final class PlayerVisualsTest {
    private static PlayerModel model(EquipmentSlot slot) {
        var mesh = slot == null ? PlayerModel.createMesh(CubeDeformation.NONE, false)
                : PlayerModel.createArmorMeshSet(new CubeDeformation(0.5f), new CubeDeformation(1)).get(slot);
        return new PlayerModel(LayerDefinition.create(mesh, 64, 64).bakeRoot(), false);
    }

    private static void assertFitted(ModelPart skin, ModelPart armor, boolean proportional) {
        assertEquals(skin.x, armor.x, 1e-5);
        assertEquals(skin.y, armor.y, 1e-5);
        assertEquals(skin.z, armor.z, 1e-5);
        assertEquals(skin.yScale, armor.yScale, 1e-5);
        if (proportional) {
            assertEquals(skin.xScale, armor.xScale, 1e-5);
            assertEquals(skin.zScale, armor.zScale, 1e-5);
        }
    }

    @Test
    void armorAlwaysSharesTheSkinSkeletonIncludingCrouchesAndIndependentHeadSizes() {
        var config = new PlayerVisualSettings();
        for (boolean proportional : new boolean[]{false, true}) {
            config.scaleArmor = proportional;
            for (int[] sizes : new int[][]{{100, 50}, {80, 45}, {100, 35}, {65, 65}, {5, 5}, {50, 100}, {100, 100}}) {
                config.headPercent = sizes[0];
                config.bodyPercent = sizes[1];
                for (float drop : new float[]{0, 4.2f}) {
                    var skin = model(null);
                    skin.head.y += drop;
                    PlayerVisuals.applyModel(skin, null, config);
                    for (var slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                            EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                        var gear = model(slot);
                        gear.head.y += drop;
                        PlayerVisuals.applyModel(gear, slot, config);
                        assertFitted(skin.head, gear.head, proportional);
                        assertFitted(skin.body, gear.body, proportional);
                        assertFitted(skin.leftArm, gear.leftArm, proportional);
                        assertFitted(skin.rightArm, gear.rightArm, proportional);
                        assertFitted(skin.leftLeg, gear.leftLeg, proportional);
                        assertFitted(skin.rightLeg, gear.rightLeg, proportional);
                        assertEquals(24, gear.leftLeg.y + 12 * gear.leftLeg.yScale, 1e-5);
                    }
                }
            }
        }
    }

    @Test
    void halfSizeWithArmorScalingOffKeepsSidePaddingWithoutFloatingOrDoublingLength() {
        var config = new PlayerVisualSettings();
        config.bodyPercent = 50;
        var helmet = model(EquipmentSlot.HEAD);
        var chest = model(EquipmentSlot.CHEST);
        PlayerVisuals.applyModel(helmet, EquipmentSlot.HEAD, config);
        PlayerVisuals.applyModel(chest, EquipmentSlot.CHEST, config);
        assertEquals(12, helmet.head.y, 1e-5);
        assertEquals(1, helmet.head.yScale, 1e-5);
        assertEquals(12, chest.body.y, 1e-5);
        assertEquals(0.5, chest.body.yScale, 1e-5);
        assertEquals(6, 10 * chest.body.xScale, 1e-5);
        assertEquals(4, 6 * chest.body.zScale, 1e-5);
        config.bodyPercent = 5;
        var tiny = model(EquipmentSlot.CHEST);
        PlayerVisuals.applyModel(tiny, EquipmentSlot.CHEST, config);
        assertEquals(0.4, 6 * tiny.body.zScale, 1e-5);
    }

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
