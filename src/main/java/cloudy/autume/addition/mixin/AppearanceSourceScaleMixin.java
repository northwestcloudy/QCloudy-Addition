package cloudy.autume.addition.mixin;

import cloudy.autume.addition.config.PlayerVisualMigration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.northwestcloudymac.dynamicplayermodel.render.PlayerModelScale", remap = false)
abstract class AppearanceSourceScaleMixin {
    // Even when disabled, the original renderer resets the scale at the end of setupAnim.
    @Inject(method = "resetPlayerScale", at = @At("HEAD"), cancellable = true, require = 0)
    private static void qca$preserveModel(CallbackInfo ci) {
        if (PlayerVisualMigration.takenOver()) ci.cancel();
    }
}
