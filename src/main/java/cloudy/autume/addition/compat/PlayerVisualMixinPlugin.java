package cloudy.autume.addition.compat;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/** Skip optional targets before Mixin attempts to resolve missing classes on a normal QCA install. */
public final class PlayerVisualMixinPlugin implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String target, String mixin) {
        if (!target.startsWith("com.northwestcloudymac.dynamicplayermodel.")) return true;
        var loader = FabricLoader.getInstance();
        return loader.isModLoaded("dynamic_player_model")
                && (!mixin.endsWith(".AppearanceModMenuMixin") || loader.isModLoaded("modmenu"));
    }

    @Override public void onLoad(String pkg) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> owned, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
