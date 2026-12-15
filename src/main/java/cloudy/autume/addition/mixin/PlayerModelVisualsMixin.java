package cloudy.autume.addition.mixin;

import cloudy.autume.addition.render.PlayerVisuals;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
abstract class PlayerModelVisualsMixin implements PlayerVisuals.ArmorModel {
    @Unique private boolean qca$armor;

    @Override
    public void qca$markArmor() {
        qca$armor = true;
    }

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
    private void qca$scalePlayerModel(AvatarRenderState state, CallbackInfo ci) {
        if (qca$armor && !PlayerVisuals.settings().scaleArmor) return;
        if (PlayerVisuals.scales(state)) PlayerVisuals.applyModel((PlayerModel) (Object) this);
    }
}
