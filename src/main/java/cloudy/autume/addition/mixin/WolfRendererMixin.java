package cloudy.autume.addition.mixin;

import cloudy.autume.addition.slayer.SvenP2Tint;
import cloudy.autume.addition.slayer.WolfBossTintAccess;
import cloudy.autume.addition.slayer.WolfSlayerClient;
import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.animal.wolf.Wolf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Tint the vanilla depth-tested model. Do not add a glowing outline or a second render pass. */
@Mixin(WolfRenderer.class)
public class WolfRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/animal/wolf/Wolf;Lnet/minecraft/client/renderer/entity/state/WolfRenderState;F)V",
            at = @At("TAIL"))
    private void qcloudy$captureTint(Wolf entity, WolfRenderState state, float delta, CallbackInfo ci) {
        boolean tint = !state.isInvisible && WolfSlayerClient.shouldTint(entity);
        long token = tint ? WolfSlayerClient.captureP2(entity) : 0;
        ((WolfBossTintAccess) state).qcloudy$setBossTint(tint, token);
        if (token != 0) SvenP2Tint.brighten(state);
    }

    @Inject(method = "getModelTint(Lnet/minecraft/client/renderer/entity/state/WolfRenderState;)I",
            at = @At("RETURN"), cancellable = true)
    private void qcloudy$tintBody(WolfRenderState state, CallbackInfoReturnable<Integer> cir) {
        WolfBossTintAccess tint = (WolfBossTintAccess) state;
        if (!tint.qcloudy$hasBossTint() || state.isInvisible) return;
        long token = tint.qcloudy$p2Token();
        int base = cir.getReturnValueI();
        cir.setReturnValue(token == 0 ? ARGB.multiply(base, SvenP2Tint.CYAN)
                : ARGB.color(ARGB.alpha(base), SvenP2Tint.CYAN));
        if (token != 0) WolfSlayerClient.onP2Tint(token);
    }
}
