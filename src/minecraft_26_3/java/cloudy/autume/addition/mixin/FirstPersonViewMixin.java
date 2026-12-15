package cloudy.autume.addition.mixin;

import cloudy.autume.addition.render.PlayerVisuals;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
abstract class FirstPersonViewMixin {
    @ModifyExpressionValue(method = "submitArmWithItem",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z"),
            slice = @Slice(from = @At(value = "FIELD",
                    target = "Lnet/minecraft/client/renderer/state/level/FirstPersonHandsAndItemsRenderState;offHandItem:Lnet/minecraft/world/item/ItemStack;")),
            allow = 1)
    private boolean qca$chooseMapGrip(boolean vanilla) {
        return PlayerVisuals.twoHandedMaps(vanilla);
    }

    @WrapMethod(method = "submitArmWithItem")
    private void qca$applyView(PlayerRenderState player, FirstPersonHandsAndItemsRenderState hands,
                               float tick, float pitch, InteractionHand hand, float swing, ItemStack item,
                               float equip, PoseStack pose, SubmitNodeCollector collector, int light,
                               Operation<Void> original) {
        if (!PlayerVisuals.viewEnabled() || hands.isScoping || player.avatarRenderState == null
                || PlayerVisuals.holdsMap(hands.mainHandItem, hands.offHandItem)) {
            original.call(player, hands, tick, pitch, hand, swing, item, equip, pose, collector, light);
            return;
        }
        boolean empty = item.isEmpty();
        if (empty && PlayerVisuals.settings().hideEmptyHand) return;

        pose.pushPose();
        try {
            PlayerVisuals.applyView(pose, hand, player.avatarRenderState.mainArm, empty);
            original.call(player, hands, tick, pitch, hand, swing, item, equip, pose, collector, light);
        } finally {
            pose.popPose();
        }
    }
}
