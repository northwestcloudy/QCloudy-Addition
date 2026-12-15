package cloudy.autume.addition.pack;

import cloudy.autume.addition.QCloudyAdditionClient;
import com.google.gson.Gson;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

import java.io.IOException;
import java.util.List;

/** Optional 3 x 2 sky atlases. Read one complete definition from the selected local pack. */
public final class ExternalSky {
    private static final Identifier DEFINITION = Identifier.fromNamespaceAndPath("qcloudy_addition", "sky/overworld.json");
    private static volatile List<Layer> layers = List.of();

    private ExternalSky() {}

    public static void register() {
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(DEFINITION,
                (ResourceManagerReloadListener) ExternalSky::reload);
    }

    public static List<Layer> layers() {
        return layers;
    }

    private static void reload(ResourceManager manager) {
        layers = List.of();
        var definition = manager.getResource(DEFINITION).orElse(null);
        if (definition == null) return;
        String pack = definition.sourcePackId();
        if (!pack.startsWith("file/") || !ExternalPack.hasSuffix(pack)) return;
        try (var reader = definition.openAsReader()) {
            Entry[] entries = new Gson().fromJson(reader, Entry[].class);
            if (entries == null || entries.length > 8) throw new IllegalArgumentException("Invalid sky layer count");
            var next = new java.util.ArrayList<Layer>();
            for (var entry : entries) {
                var layer = entry.layer();
                if (manager.getResource(layer.texture()).filter(r -> pack.equals(r.sourcePackId())).isEmpty()) {
                    throw new IllegalArgumentException("Sky texture missing from its pack");
                }
                next.add(layer);
            }
            layers = List.copyOf(next);
        } catch (IOException | RuntimeException e) {
            QCloudyAdditionClient.LOGGER.warn("Ignoring invalid QCA sky definition in {}", pack, e);
        }
    }

    record Entry(String file, int start, int full, int fade, int end, boolean additive, float rotation) {
        Layer layer() {
            if (file == null || !file.matches("[a-z0-9_]{1,64}") || !Float.isFinite(rotation)) {
                throw new IllegalArgumentException("Invalid sky texture or rotation");
            }
            var texture = Identifier.fromNamespaceAndPath("qcloudy_addition", "textures/sky/" + file + ".png");
            return new Layer(texture, start, full, fade, end, additive, rotation);
        }
    }

    // Times are minutes past midnight. A layer can span midnight.
    public record Layer(Identifier texture, int start, int full, int fade, int end, boolean additive, float rotation) {
        public Layer {
            if (Math.min(Math.min(start, full), Math.min(fade, end)) < 0
                    || Math.max(Math.max(start, full), Math.max(fade, end)) >= 1440
                    || elapsed(full, start) == 0 || elapsed(full, start) > elapsed(fade, start)
                    || elapsed(fade, start) >= elapsed(end, start)) {
                throw new IllegalArgumentException("Invalid sky fade times");
            }
        }

        private static int elapsed(int minute, int start) {
            return Math.floorMod(minute - start, 1440);
        }

        public float opacity(long ticks) {
            float minute = Math.floorMod(ticks, 24000) * (1440f / 24000f) + 360;
            float age = (minute - start + 1440) % 1440;
            if (age >= elapsed(end, start)) return 0;
            if (age < elapsed(full, start)) return age / elapsed(full, start);
            if (age < elapsed(fade, start)) return 1;
            return (elapsed(end, start) - age) / elapsed(end, fade);
        }
    }
}
