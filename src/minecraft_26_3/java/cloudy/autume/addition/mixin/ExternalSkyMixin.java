package cloudy.autume.addition.mixin;

import cloudy.autume.addition.pack.ExternalSky;
import cloudy.autume.addition.pack.SkyAtlasRenderer;
import com.mojang.renderpearl.api.commands.RenderPass;
import net.minecraft.client.renderer.SkyRenderer;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
abstract class ExternalSkyMixin {
    @Unique private SkyAtlasRenderer qca$sky;

    @Inject(method = "render", at = @At("HEAD"))
    private void qca$prepare(CallbackInfo ci) {
        var layers = ExternalSky.layers();
        if (layers.isEmpty()) {
            qca$release();
            return;
        }
        if (qca$sky == null) qca$sky = new SkyAtlasRenderer();
        qca$sky.prepare(layers);
    }

    @Inject(method = "renderSkyDisc", at = @At("RETURN"))
    private void qca$draw(RenderPass pass, Vector3fc color, CallbackInfo ci) {
        if (qca$sky != null) qca$sky.draw(pass);
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void qca$close(CallbackInfo ci) {
        qca$release();
    }

    @Unique
    private void qca$release() {
        if (qca$sky != null) {
            qca$sky.close();
            qca$sky = null;
        }
    }
}
