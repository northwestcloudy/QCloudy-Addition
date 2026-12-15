package cloudy.autume.addition.mixin;

import cloudy.autume.addition.render.PlayerVisuals;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
abstract class PlayerModelVisualsMixin implements PlayerVisuals.ArmorModel {
    @Unique private EquipmentSlot qca$armorSlot;

    @Override
    public void qca$markArmor(EquipmentSlot slot) {
        qca$armorSlot = slot;
    }

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
    private void qca$scalePlayerModel(AvatarRenderState state, CallbackInfo ci) {
        if (PlayerVisuals.scales(state)) {
            PlayerVisuals.applyModel((PlayerModel) (Object) this, qca$armorSlot, PlayerVisuals.settings());
        }
    }
}
