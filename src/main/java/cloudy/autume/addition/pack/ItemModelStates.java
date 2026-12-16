package cloudy.autume.addition.pack;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Compare functional selectors once during resource preparation, never while drawing an item. */
final class ItemModelStates {
    private static final int MAX_BYTES = 256 * 1024;
    private static final String SERVER = "hypixel_skyblock";

    private ItemModelStates() {}

    static Map<Identifier, Set<String>> load(ResourceManager manager, Map<String, Identifier> base) {
        if (base.isEmpty() || !manager.getNamespaces().contains(SERVER)) return Map.of();
        Map<Identifier, Set<String>> result = new HashMap<>();
        manager.listResources("items", id -> SERVER.equals(id.getNamespace()) && id.getPath().endsWith(".json"))
                .forEach((id, resource) -> {
                    String path = id.getPath();
                    Identifier model = Identifier.fromNamespaceAndPath(SERVER, path.substring(6, path.length() - 5));
                    read(result, model, resource, true);
                });
        for (Identifier model : base.values()) {
            Identifier file = Identifier.fromNamespaceAndPath(model.getNamespace(), "items/" + model.getPath() + ".json");
            manager.getResource(file).ifPresent(resource -> read(result, model, resource, false));
        }
        return Map.copyOf(result);
    }

    private static void read(Map<Identifier, Set<String>> result, Identifier model, Resource resource, boolean source) {
        try (var stream = resource.open()) {
            byte[] bytes = stream.readNBytes(MAX_BYTES + 1);
            if (bytes.length > MAX_BYTES) throw new IOException("Oversized item definition");
            Set<String> properties = properties(JsonParser.parseString(new String(bytes, StandardCharsets.UTF_8)));
            if (!properties.isEmpty()) result.put(model, properties);
        } catch (IOException | RuntimeException ignored) {
            // Unknown source behavior must not be stripped by a generic texture rule.
            if (source) result.put(model, Set.of("!unknown"));
        }
    }

    static Set<String> properties(JsonElement definition) {
        Set<String> properties = new HashSet<>();
        collect(definition.getAsJsonObject().get("model"), properties, 0);
        return Set.copyOf(properties);
    }

    private static void collect(JsonElement node, Set<String> properties, int depth) {
        if (depth > 48) throw new IllegalArgumentException("Nested item model");
        if (node == null || node.isJsonNull()) throw new IllegalArgumentException("Missing item model");
        if (node.isJsonArray()) {
            for (var child : node.getAsJsonArray()) collect(child, properties, depth + 1);
        } else if (node.isJsonObject()) {
            JsonObject object = node.getAsJsonObject();
            if (object.has("property")) {
                String property = object.get("property").getAsString();
                if (property.startsWith("minecraft:")) property = property.substring("minecraft:".length());
                // A different GUI/hand shape alone does not indicate a gameplay state.
                if (!property.equals("display_context")) {
                    for (String field : new String[]{"predicate", "component", "value", "index", "keybind"}) {
                        if (object.has(field)) property += "/" + field + "=" + object.get(field);
                    }
                    properties.add(property);
                }
            }
            for (var entry : object.entrySet()) {
                if (entry.getValue().isJsonObject() || entry.getValue().isJsonArray())
                    collect(entry.getValue(), properties, depth + 1);
            }
        }
    }
}
