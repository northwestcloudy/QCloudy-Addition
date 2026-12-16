package cloudy.autume.addition.mixin;

import cloudy.autume.addition.combat.MobNameplates;
import cloudy.autume.addition.config.ConfigManager;
import net.minecraft.client.renderer.entity.DisplayRenderer;
import net.minecraft.client.renderer.entity.state.TextDisplayEntityRenderState;
import net.minecraft.world.entity.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DisplayRenderer.TextDisplayRenderer.class)
abstract class MobTextDisplayMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Display$TextDisplay;Lnet/minecraft/client/renderer/entity/state/TextDisplayEntityRenderState;F)V",
            at = @At("TAIL"))
    private void qca$filterMobLabel(Display.TextDisplay entity, TextDisplayEntityRenderState state,
                                    float partialTick, CallbackInfo ci) {
        if (state.textRenderState != null && ConfigManager.get().combat.hideOrdinaryMobTags
                && MobNameplates.shouldHide(entity, state.textRenderState.text())) {
            state.textRenderState = null;
            state.cachedInfo = null;
        }
    }
}
