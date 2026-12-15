package cloudy.autume.addition.mixin;

import cloudy.autume.addition.compat.MinecraftClientCompat;
import cloudy.autume.addition.config.ConfigManager;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.scores.Team;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    // Only change the camera identity comparison. Vanilla still handles F1, distance,
    // the formatted display name, attachment point and below-name scoreboard line.
    @ModifyExpressionValue(
            method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;D)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getCameraEntity()Lnet/minecraft/world/entity/Entity;")
    )
    private Entity qca$showOwnNameTag(Entity camera, LivingEntity entity) {
        if (camera != entity) return camera;
        Minecraft client = Minecraft.getInstance();
        if (entity != client.player || !ConfigManager.get().hudStyle.showOwnNameTag
                || client.options.getCameraType().isFirstPerson()
                || MinecraftClientCompat.screen(client) instanceof AbstractContainerScreen<?>
                || entity.isSpectator() || entity.isInvisible()) return camera;

        // Vanilla skips team visibility rules for the local player.
        Team team = entity.getTeam();
        if (team != null && (team.getNameTagVisibility() == Team.Visibility.NEVER
                || team.getNameTagVisibility() == Team.Visibility.HIDE_FOR_OWN_TEAM)) return camera;
        return null;
    }
}
