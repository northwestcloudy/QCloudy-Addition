package cloudy.autume.addition.mixin;

import cloudy.autume.addition.QCloudyAdditionClient;
import cloudy.autume.addition.config.PlayerVisualMigration;
import com.llamalad7.mixinextras.sugar.Local;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.PrintWriter;

@Mixin(Options.class)
abstract class OptionsMixin {
    @Unique private static final String QCA_LEGACY_OPEN = "key_key.dynamic_player_model.open_config";
    @Unique private static final String QCA_LEGACY_EMPTY = "key_key.dynamic_player_model.toggle_hide_empty_hands";
    @Unique private String qca$legacyOpen;
    @Unique private String qca$legacyEmpty;

    // Vanilla saves options during startup, before CLIENT_STARTED. All registered bindings are loaded here.
    @Inject(method = "load", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;resetMapping()V"))
    private void qca$importAppearanceKeys(CallbackInfo ci, @Local(ordinal = 0) CompoundTag rawOptions) {
        if (!PlayerVisualMigration.imported()) return;
        if (!PlayerVisualMigration.takenOver() && FabricLoader.getInstance().isModLoaded("dynamic_player_model")) return;
        qca$legacyOpen = rawOptions.getString(QCA_LEGACY_OPEN).orElse(null);
        qca$legacyEmpty = rawOptions.getString(QCA_LEGACY_EMPTY).orElse(null);
        String open = qca$legacyOpen == null && PlayerVisualMigration.takenOver() ? "key.keyboard.f8" : qca$legacyOpen;
        QCloudyAdditionClient.importAppearanceKeys(open, qca$legacyEmpty);
    }

    // The first launch returns before resetMapping if options.txt does not exist yet.
    @Inject(method = "load", at = @At(value = "RETURN", ordinal = 0))
    private void qca$firstAppearanceKeys(CallbackInfo ci) {
        if (PlayerVisualMigration.takenOver()) {
            QCloudyAdditionClient.importAppearanceKeys("key.keyboard.f8", null);
            KeyMapping.resetMapping();
        }
    }

    // Keep the two source settings as inert data without registering a second set of controls.
    @Inject(method = "save", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Options;processOptions(Lnet/minecraft/client/Options$FieldAccess;)V",
            shift = At.Shift.AFTER))
    private void qca$preserveAppearanceKeys(CallbackInfo ci, @Local PrintWriter writer) {
        if (qca$legacyOpen != null) writer.println(QCA_LEGACY_OPEN + ":" + qca$legacyOpen);
        if (qca$legacyEmpty != null) writer.println(QCA_LEGACY_EMPTY + ":" + qca$legacyEmpty);
    }
}
