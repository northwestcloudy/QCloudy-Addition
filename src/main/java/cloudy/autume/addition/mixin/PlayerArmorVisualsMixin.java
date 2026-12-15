package cloudy.autume.addition.mixin;

import cloudy.autume.addition.render.PlayerVisuals;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(HumanoidArmorLayer.class)
abstract class PlayerArmorVisualsMixin {
    @WrapMethod(method = "renderArmorPiece")
    private void qca$scaleArmor(PoseStack pose, SubmitNodeCollector collector, ItemStack item,
                                EquipmentSlot slot, int light, HumanoidRenderState state, Operation<Void> original) {
        if (!PlayerVisuals.settings().scaleArmor || !(state instanceof AvatarRenderState avatar)
                || !PlayerVisuals.scales(avatar) || !HumanoidArmorLayer.shouldRender(item, slot)) {
            original.call(pose, collector, item, slot, light, state);
            return;
        }
        pose.pushPose();
        try {
            PlayerVisuals.applyArmor(pose, slot);
            original.call(pose, collector, item, slot, light, state);
        } finally {
            pose.popPose();
        }
    }
}
