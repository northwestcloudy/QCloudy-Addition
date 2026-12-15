package cloudy.autume.addition.mixin;

import cloudy.autume.addition.config.PlayerVisualMigration;
import cloudy.autume.addition.config.ConfigScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.northwestcloudymac.dynamicplayermodel.compat.DynamicPlayerModelModMenu", remap = false)
abstract class AppearanceModMenuMixin {
    @Inject(method = "getModConfigScreenFactory", at = @At("HEAD"), cancellable = true, require = 0)
    private void qca$openActiveSettings(CallbackInfoReturnable<ConfigScreenFactory<?>> cir) {
        if (PlayerVisualMigration.takenOver()) cir.setReturnValue(ConfigScreen::playerAppearance);
    }
}
