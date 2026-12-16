package cloudy.autume.addition.mixin;

import cloudy.autume.addition.pack.ExternalMenus;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ContainerScreen.class)
abstract class ExternalMenuBackgroundMixin implements ExternalMenus.View {
    @Unique private final ExternalMenus.Layout qca$layout = new ExternalMenus.Layout();
    @Unique private long qca$blankCells;

    @Inject(method = "extractBackground", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"),
            cancellable = true)
    private void qca$menuBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        qca$blankCells = ExternalMenus.draw((ContainerScreen) (Object) this, graphics, qca$layout);
        if (qca$blankCells != 0) ci.cancel();
    }

    @Override
    public boolean qca$blankSlot(Slot slot) {
        return slot != null && slot.index >= 0 && slot.index < 54 && (qca$blankCells & (1L << slot.index)) != 0;
    }
}
