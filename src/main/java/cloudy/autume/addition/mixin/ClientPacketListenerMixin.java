package cloudy.autume.addition.mixin;

import cloudy.autume.addition.fishing.FishingBiteAlert;
import cloudy.autume.addition.slayer.WolfSlayerClient;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Observes short-lived received entity metadata after vanilla has applied it. */
@Mixin(value = ClientPacketListener.class, priority = 950)
public abstract class ClientPacketListenerMixin {
    // Vanilla randomizes the individual positions in a particle event. Keep the
    // shared origin only if this call actually created a visible SOUL particle.
    @WrapMethod(method = "handleParticleEvent")
    private void qca$observeSoulPair(ClientboundLevelParticlesPacket packet, Operation<Void> original) {
        WolfParticleEventAccessor event = (WolfParticleEventAccessor) (Object) packet;
        boolean pair = event.qca$count() == 2 && event.qca$particle().getType() == ParticleTypes.SOUL
                && Minecraft.getInstance().isSameThread();
        int before = pair ? WolfSlayerClient.visibleSoulCount() : -1;
        original.call(packet);
        if (before >= 0 && WolfSlayerClient.visibleSoulCount() > before) {
            WolfSlayerClient.onSoulBurst(event.qca$x(), event.qca$y(), event.qca$z());
        }
    }

    @Inject(method = "handleSetEntityData", at = @At("TAIL"))
    private void qca$observeFishingBiteMarker(ClientboundSetEntityDataPacket packet, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null) return;
        Entity entity = client.level.getEntity(packet.id());
        if (entity instanceof ArmorStand armorStand) {
            FishingBiteAlert.onArmorStandMetadata(client, armorStand);
            WolfSlayerClient.onStandChanged(armorStand);
        }
    }
}
