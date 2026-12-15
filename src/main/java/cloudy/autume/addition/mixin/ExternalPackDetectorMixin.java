package cloudy.autume.addition.mixin;

import cloudy.autume.addition.pack.ExternalPack;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.repository.PackDetector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.nio.file.Path;

@Mixin(PackDetector.class)
abstract class ExternalPackDetectorMixin {
    // Keep vanilla's path validation, file type checks, metadata and pack ordering.
    @ModifyExpressionValue(method = "detectPackResources",
            at = @At(value = "INVOKE", target = "Ljava/lang/String;endsWith(Ljava/lang/String;)Z"))
    private boolean qca$recognizeArchive(boolean accepted, @Local(argsOnly = true) Path path) {
        if (accepted || !ExternalPack.hasSuffix(path.getFileName().toString())) return accepted;
        var client = Minecraft.getInstance();
        return client != null && ExternalPack.inPackDirectory(path, client.getResourcePackDirectory());
    }
}
