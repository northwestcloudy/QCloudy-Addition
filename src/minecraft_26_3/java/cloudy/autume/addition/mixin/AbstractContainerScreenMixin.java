package cloudy.autume.addition.mixin;

import cloudy.autume.addition.dungeon.DungeonQuickViewManager;
import cloudy.autume.addition.dungeon.TerminalMiddleClick;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Reads Group Builder clicks and optionally replaces physical terminal left clicks. */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
    @Shadow private boolean doubleclick;

    @ModifyArgs(method = "mouseClicked", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;slotClicked(Lnet/minecraft/world/inventory/Slot;ILnet/minecraft/client/input/MouseButtonEvent;Lnet/minecraft/world/inventory/ContainerInput;)V"))
    private void qca$convertTerminalLeftClick(Args args, MouseButtonEvent click, boolean doubled) {
        MouseButtonEvent slotClick = args.get(2);
        if (slotClick.button() != InputConstants.MOUSE_BUTTON_LEFT || !TerminalMiddleClick.shouldConvert((AbstractContainerScreen<?>) (Object) this,
                args.get(0), args.get(1), 0, args.get(3), slotClick.hasShiftDown())) return;
        args.set(2, new MouseButtonEvent(slotClick.x(), slotClick.y(),
                new MouseButtonInfo(InputConstants.MOUSE_BUTTON_MIDDLE, slotClick.modifiers())));
        args.set(3, ContainerInput.CLONE);
        // Vanilla sets skipNextRelease after this invocation. PICKUP_ALL is
        // checked before that flag, so its double-click branch must also stop.
        doubleclick = false;
    }

    @Inject(method = "slotClicked(Lnet/minecraft/world/inventory/Slot;IILnet/minecraft/world/inventory/ContainerInput;)V", at = @At("HEAD"))
    private void qca$captureGroupBuilderFloor(Slot slot, int slotId, int buttonNum,
                                               ContainerInput input, CallbackInfo callback) {
        DungeonQuickViewManager.onContainerSlotClick(
                (AbstractContainerScreen<?>) (Object) this, slot, buttonNum, input);
    }
}
