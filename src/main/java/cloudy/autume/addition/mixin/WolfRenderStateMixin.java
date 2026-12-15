package cloudy.autume.addition.mixin;

import cloudy.autume.addition.slayer.WolfBossTintAccess;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(WolfRenderState.class)
public class WolfRenderStateMixin implements WolfBossTintAccess {
    @Unique private boolean qcloudy$bossTint;
    @Unique private boolean qcloudy$host;
    @Unique private long qcloudy$p2Token;

    @Override
    public void qcloudy$setBossTint(boolean value, boolean host, long p2Token) {
        qcloudy$bossTint = value;
        qcloudy$host = value && host;
        qcloudy$p2Token = value ? p2Token : 0;
    }

    @Override
    public boolean qcloudy$isHost() {
        return qcloudy$host;
    }

    @Override
    public boolean qcloudy$hasBossTint() {
        return qcloudy$bossTint;
    }

    @Override
    public long qcloudy$p2Token() {
        return qcloudy$p2Token;
    }
}
