package cloudy.autume.addition.mixin;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The packet's field names are shared by the record and the older client class. */
@Mixin(ClientboundLevelParticlesPacket.class)
public interface WolfParticleEventAccessor {
    @Accessor("particle") ParticleOptions qca$particle();
    @Accessor("count") int qca$count();
    @Accessor("x") double qca$x();
    @Accessor("y") double qca$y();
    @Accessor("z") double qca$z();
}
