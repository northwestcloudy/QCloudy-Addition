package cloudy.autume.addition.mixin;

import cloudy.autume.addition.slayer.SvenP2Tint;
import cloudy.autume.addition.slayer.WolfBossTintAccess;
import cloudy.autume.addition.slayer.WolfOutline;
import cloudy.autume.addition.slayer.WolfSlayerClient;
import cloudy.autume.addition.slayer.WolfSlayerClient.Highlight;
import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.animal.wolf.Wolf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Tint the visible model and keep the independently masked vanilla outline. */
@Mixin(WolfRenderer.class)
public class WolfRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/animal/wolf/Wolf;Lnet/minecraft/client/renderer/entity/state/WolfRenderState;F)V",
            at = @At("TAIL"))
    private void qcloudy$captureTint(Wolf entity, WolfRenderState state, float delta, CallbackInfo ci) {
        Highlight mark = state.isInvisible ? Highlight.NONE : WolfSlayerClient.highlight(entity);
        boolean outlined = mark != Highlight.NONE && WolfOutline.apply(entity, state, delta);
        boolean host = mark == Highlight.P1_HOST || mark == Highlight.P2_HOST;
        long token = mark == Highlight.P2_HOST ? WolfSlayerClient.captureP2(entity, outlined) : 0;
        ((WolfBossTintAccess) state).qcloudy$setBossTint(host || mark == Highlight.BODY, host, token);
        if (host) SvenP2Tint.brighten(state);
    }

    @Inject(method = "getModelTint(Lnet/minecraft/client/renderer/entity/state/WolfRenderState;)I",
            at = @At("RETURN"), cancellable = true)
    private void qcloudy$tintAndCountOutline(WolfRenderState state, CallbackInfoReturnable<Integer> cir) {
        WolfBossTintAccess mark = (WolfBossTintAccess) state;
        if (!mark.qcloudy$hasBossTint() || state.isInvisible) return;
        long token = mark.qcloudy$p2Token();
        int base = cir.getReturnValueI();
        cir.setReturnValue(!mark.qcloudy$isHost() ? ARGB.multiply(base, WolfOutline.CYAN)
                : ARGB.color(ARGB.alpha(base), WolfOutline.CYAN));
        if (token > 0 && state.outlineColor == WolfOutline.CYAN) WolfSlayerClient.onP2Tint(token);
    }
}
