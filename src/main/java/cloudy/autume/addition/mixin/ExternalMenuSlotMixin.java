package cloudy.autume.addition.mixin;

import cloudy.autume.addition.pack.ExternalMenus;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
abstract class ExternalMenuSlotMixin {
    @Shadow protected Slot hoveredSlot;

    @Inject(method = "extractSlot", at = @At("HEAD"), cancellable = true)
    private void qca$skipDecoration(GuiGraphicsExtractor graphics, Slot slot, int x, int y, CallbackInfo ci) {
        if (this instanceof ExternalMenus.View view && view.qca$blankSlot(slot)) ci.cancel();
    }

    @Inject(method = {"extractSlotHighlightBack", "extractSlotHighlightFront", "extractTooltip"},
            at = @At("HEAD"), cancellable = true)
    private void qca$skipDecorationHover(CallbackInfo ci) {
        if (this instanceof ExternalMenus.View view && view.qca$blankSlot(hoveredSlot)) ci.cancel();
    }
}
