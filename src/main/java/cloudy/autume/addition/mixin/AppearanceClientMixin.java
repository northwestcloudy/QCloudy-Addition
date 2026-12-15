package cloudy.autume.addition.mixin;

import cloudy.autume.addition.config.PlayerVisualMigration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.northwestcloudymac.dynamicplayermodel.DynamicPlayerModelClient", remap = false)
abstract class AppearanceClientMixin {
    @Inject(method = "onInitializeClient", at = @At("HEAD"), require = 0)
    private void qca$beginImport(CallbackInfo ci) {
        PlayerVisualMigration.sourceStarting(true);
    }

    @Inject(method = "registerKeyMappings", at = @At("HEAD"), cancellable = true, require = 0)
    private static void qca$transferAppearance(CallbackInfo ci) {
        if (PlayerVisualMigration.takeOver()) ci.cancel();
    }

    @Inject(method = "onInitializeClient", at = @At("RETURN"), require = 0)
    private void qca$endImport(CallbackInfo ci) {
        PlayerVisualMigration.sourceStarting(false);
    }
}
