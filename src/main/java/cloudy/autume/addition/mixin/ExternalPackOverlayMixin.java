package cloudy.autume.addition.mixin;

import cloudy.autume.addition.pack.ExternalPack;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.FilePackResources;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.io.File;
import java.util.List;

@Mixin(FilePackResources.FileResourcesSupplier.class)
abstract class ExternalPackOverlayMixin {
    @Shadow @Final private File content;

    @ModifyExpressionValue(method = {"openResources", "openFull"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/packs/repository/Pack$Metadata;overlays()Ljava/util/List;"))
    private List<String> qca$mountAssets(List<String> layers) {
        var client = Minecraft.getInstance();
        return client == null ? layers : ExternalPack.overlays(content.toPath(), client.getResourcePackDirectory(), layers);
    }
}
