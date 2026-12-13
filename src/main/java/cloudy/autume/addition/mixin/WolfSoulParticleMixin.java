package cloudy.autume.addition.mixin;

import cloudy.autume.addition.slayer.WolfSlayerClient;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public class WolfSoulParticleMixin {
    @Inject(method = "createParticle", at = @At("RETURN"))
    private void qca$visibleSoul(ParticleOptions options, double x, double y, double z,
                                 double dx, double dy, double dz, CallbackInfoReturnable<Particle> result) {
        if (result.getReturnValue() == null) return;
        if (options.getType() == ParticleTypes.SOUL || options.getType() == ParticleTypes.ANGRY_VILLAGER) {
            WolfSlayerClient.onParticle(options.getType() == ParticleTypes.SOUL, x, y, z);
        }
    }
}
