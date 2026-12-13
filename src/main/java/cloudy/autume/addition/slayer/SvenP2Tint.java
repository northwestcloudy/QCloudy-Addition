package cloudy.autume.addition.slayer;

import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Only the selected Chief's vanilla render state changes. The entity and depth test stay untouched. */
public final class SvenP2Tint {
    public static final int CYAN = 0xFF24FFFF;
    private static final Map<Identifier, Identifier> LIGHT_COATS = lightCoats();

    private SvenP2Tint() {}

    public static void brighten(WolfRenderState state) {
        if (state.isInvisible) return;
        state.lightCoords = LightCoordsUtil.FULL_BRIGHT;
        state.texture = LIGHT_COATS.getOrDefault(state.texture, state.texture);
    }

    // A multiplicative cyan tint cannot brighten dark fur. Only remap known dark vanilla
    // coats, preserving the face, age and tame variant. Custom texture IDs pass through.
    private static Map<Identifier, Identifier> lightCoats() {
        Map<Identifier, Identifier> coats = new HashMap<>();
        for (String suffix : List.of("", "_angry", "_tame", "_baby", "_angry_baby", "_tame_baby")) {
            Identifier snowy = texture("snowy", suffix);
            for (String coat : List.of("black", "chestnut", "rusty", "spotted", "striped", "woods")) {
                coats.put(texture(coat, suffix), snowy);
            }
        }
        return Map.copyOf(coats);
    }

    private static Identifier texture(String coat, String suffix) {
        return Identifier.withDefaultNamespace("textures/entity/wolf/wolf_" + coat + suffix + ".png");
    }
}
