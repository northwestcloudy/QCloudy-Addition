package cloudy.autume.addition.mixin;

import cloudy.autume.addition.QCloudyAdditionClient;
import cloudy.autume.addition.chat.ChatPeekManager;
import cloudy.autume.addition.compat.MinecraftClientCompat;
import cloudy.autume.addition.config.ConfigManager;
import cloudy.autume.addition.config.ConfigScreen;
import cloudy.autume.addition.inventory.CursorPositionSaver;
import cloudy.autume.addition.tracker.HypixelSessionTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import com.mojang.blaze3d.platform.InputConstants;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MouseHandler.class, priority = 950)
public abstract class MouseHandlerMixin {
    @Shadow @Final private Minecraft minecraft;
    @Shadow private double xpos;
    @Shadow private double ypos;

    @Inject(method = "grabMouse", at = @At("HEAD"))
    private void aca$captureOriginalCursor(CallbackInfo ci) {
        CursorPositionSaver.captureOriginal(xpos, ypos);
    }

    @Inject(method = "grabMouse", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Minecraft;getWindow()Lcom/mojang/blaze3d/platform/Window;", ordinal = 2))
    private void aca$captureCenteredCursor(CallbackInfo ci) {
        CursorPositionSaver.captureCentered(xpos, ypos);
    }

    @Inject(method = "releaseMouse", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Minecraft;getWindow()Lcom/mojang/blaze3d/platform/Window;", ordinal = 2))
    private void aca$restoreCursor(CallbackInfo ci) {
        var restored = CursorPositionSaver.restore(xpos, ypos);
        if (restored != null) {
            xpos = restored.x();
            ypos = restored.y();
        }
    }

    @Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
    private void aca$handleMouseChords(long window, MouseButtonInfo button, int action, CallbackInfo ci) {
        if (action != InputConstants.PRESS || window == 0 || window != minecraft.getWindow().handle()
                || MinecraftClientCompat.screen(minecraft) != null || MinecraftClientCompat.hasOverlay(minecraft)) return;
        MouseButtonEvent event = new MouseButtonEvent(xpos, ypos, button);
        if (QCloudyAdditionClient.matchesMouseChord(
                QCloudyAdditionClient.ChordAction.OPEN_CONFIG, event)) {
            MinecraftClientCompat.setScreen(minecraft, new ConfigScreen(null));
            ci.cancel();
            return;
        }
        if (ConfigManager.get().inventory.shardFusionHelper && QCloudyAdditionClient.matchesMouseChord(
                QCloudyAdditionClient.ChordAction.OPEN_SHARD_FUSION, event)) {
            QCloudyAdditionClient.openShardFusionGuide(minecraft, null, "");
            ci.cancel();
            return;
        }

        var chat = ConfigManager.get().chat;
        // Let vanilla update the held state for an explicitly bound Chat Peek chord.
        if (chat.chatPeek && QCloudyAdditionClient.matchesMouseChord(
                QCloudyAdditionClient.ChordAction.PEEK_CHAT, event)) return;
        if (QCloudyAdditionClient.matchesMouseChord(QCloudyAdditionClient.ChordAction.OPEN_APPEARANCE, event)
                && QCloudyAdditionClient.tryOpenPlayerAppearance(minecraft)) {
            ci.cancel();
            return;
        }
        if (QCloudyAdditionClient.matchesMouseChord(QCloudyAdditionClient.ChordAction.TOGGLE_EMPTY_HAND, event)
                && QCloudyAdditionClient.tryToggleEmptyHand(minecraft)) {
            ci.cancel();
            return;
        }

        if (button.button() != InputConstants.MOUSE_BUTTON_MIDDLE) return;
        if (!chat.middleClickLd || !HypixelSessionTracker.isSkyBlockConfirmed()
                || !minecraft.isWindowActive() || !minecraft.mouseHandler.isMouseGrabbed()
                || minecraft.isPaused() || minecraft.level == null || minecraft.player == null
                || minecraft.player.containerMenu != minecraft.player.inventoryMenu) return;
        var connection = minecraft.getConnection();
        if (connection == null || !connection.isAcceptingMessages()) return;
        connection.sendCommand("ld");
        ci.cancel();
    }

    @Inject(method = "onScroll", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Inventory;getSelectedSlot()I"), cancellable = true)
    private void aca$keepHotbarStillWhileScrollingChat(long window, double horizontal, double vertical,
                                                        CallbackInfo ci) {
        if (ChatPeekManager.scrollsChat()) ci.cancel();
    }

    @ModifyVariable(method = "onScroll", at = @At(value = "STORE"), name = "wheel")
    private int aca$scrollPeekedChat(int wheel) {
        if (ChatPeekManager.scrollsChat()) MinecraftClientCompat.chat(Minecraft.getInstance()).scrollChat(wheel);
        return wheel;
    }
}
