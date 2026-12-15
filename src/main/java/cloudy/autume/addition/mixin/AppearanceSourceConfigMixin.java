package cloudy.autume.addition.mixin;

import cloudy.autume.addition.config.PlayerVisualMigration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.northwestcloudymac.dynamicplayermodel.config.PlayerScaleConfig", remap = false)
abstract class AppearanceSourceConfigMixin {
    // The source normally rewrites its file even on load or a parse failure.
    @Inject(method = "save(Ljava/nio/file/Path;Lcom/northwestcloudymac/dynamicplayermodel/config/PlayerScaleConfig;)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private static void qca$preserveSource(CallbackInfo ci) {
        if (PlayerVisualMigration.keepSourceFile()) ci.cancel();
    }
}
