package cloudy.autume.addition.slayer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.function.Predicate;

/** Vanilla glow has no terrain depth test. Withhold the whole outline on obstructed
 * sight lines, retaining the solver's selection independently of the camera. */
public final class WolfOutline {
    public static final int CYAN = 0xFF24FFFF;

    private WolfOutline() {}

    public static boolean apply(Wolf wolf, WolfRenderState state, float delta) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level != wolf.level() || state.isInvisible) return false;
        var camera = client.getEntityRenderDispatcher().camera;
        Vec3 view = camera != null && camera.isInitialized() && camera.isDetached()
                ? camera.position() : client.player.getEyePosition(delta);
        return applyIfClear(state, point -> client.level.clip(new ClipContext(view, point,
                ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, client.player)).getType() == HitResult.Type.MISS);
    }

    static boolean applyIfClear(WolfRenderState state, Predicate<Vec3> visible) {
        if (state.isInvisible) return false;
        // Cover the head and tail beyond the collision box. Keep the bottom probes
        // slightly above the paws so standing on a full block doesn't hide the wolf.
        double radius = state.boundingBoxWidth * .95;
        double height = state.boundingBoxHeight;
        if (!visible.test(new Vec3(state.x, state.y + state.eyeHeight, state.z))) return false;
        for (int dx = -1; dx <= 1; dx += 2) {
            for (int dz = -1; dz <= 1; dz += 2) {
                double x = state.x + dx * radius, z = state.z + dz * radius;
                if (!visible.test(new Vec3(x, state.y + height * .08, z))
                        || !visible.test(new Vec3(x, state.y + height, z))) return false;
            }
        }
        state.outlineColor = CYAN;
        return true;
    }
}
