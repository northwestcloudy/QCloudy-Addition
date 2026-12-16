package cloudy.autume.addition.mixin;

import cloudy.autume.addition.pack.ExternalItemModels;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ItemModelResolver.class)
abstract class ExternalItemModelMixin {
    // Substitute only the local model key. The stack, its glint and all server data are untouched.
    @ModifyVariable(method = "appendItemLayers", at = @At("STORE"), ordinal = 0)
    private Identifier qca$externalModel(Identifier original, @Local(argsOnly = true) ItemStack stack,
                                         @Local(argsOnly = true) ItemDisplayContext context,
                                         @Local(argsOnly = true) ItemOwner owner) {
        return ExternalItemModels.resolve(original, stack, context, owner);
    }
}
