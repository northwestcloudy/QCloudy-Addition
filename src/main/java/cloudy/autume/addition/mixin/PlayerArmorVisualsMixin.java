package cloudy.autume.addition.mixin;

import cloudy.autume.addition.render.PlayerVisuals;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HumanoidArmorLayer.class)
abstract class PlayerArmorVisualsMixin {
    // Vanilla bakes each armor slot as a PlayerModel. Mark that instance before its deferred setupAnim.
    @Inject(method = "getArmorModel", at = @At("RETURN"))
    private void qca$identifyArmor(HumanoidRenderState state, EquipmentSlot slot,
                                   CallbackInfoReturnable<HumanoidModel<?>> cir) {
        if (cir.getReturnValue() instanceof PlayerVisuals.ArmorModel armor) armor.qca$markArmor(slot);
    }
}
