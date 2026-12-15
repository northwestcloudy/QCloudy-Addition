package cloudy.autume.addition.mixin;

import cloudy.autume.addition.render.PlayerVisuals;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
abstract class PlayerModelVisualsMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
    private void qca$scalePlayerModel(AvatarRenderState state, CallbackInfo ci) {
        if (PlayerVisuals.scales(state)) PlayerVisuals.applyModel((PlayerModel) (Object) this);
    }

    @WrapMethod(method = "translateToHand(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lnet/minecraft/world/entity/HumanoidArm;Lcom/mojang/blaze3d/vertex/PoseStack;)V")
    private void qca$keepVanillaItemSize(AvatarRenderState state, HumanoidArm arm, PoseStack pose,
                                        Operation<Void> original) {
        if (PlayerVisuals.settings().scaleHeldItems || !PlayerVisuals.scales(state)) {
            original.call(state, arm, pose);
            return;
        }
        ModelPart part = ((PlayerModel) (Object) this).getArm(arm);
        float scale = PlayerVisuals.settings().bodyPercent / 100.0f;
        float x = part.xScale;
        float y = part.yScale;
        float z = part.zScale;
        part.xScale /= scale;
        part.yScale /= scale;
        part.zScale /= scale;
        try {
            original.call(state, arm, pose);
        } finally {
            part.xScale = x;
            part.yScale = y;
            part.zScale = z;
        }
    }
}
