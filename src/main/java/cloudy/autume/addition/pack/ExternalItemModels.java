package cloudy.autume.addition.pack;

import cloudy.autume.addition.inventory.SkyBlockItemData;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Opt-in item definitions live in the external pack's namespace, never over vanilla paper. */
public final class ExternalItemModels {
    private static final String FOLDER = "items/overrides/";
    private static final String NS = "qcloudy_addition";
    // Stack data is immutable. Avoid copying a large bag of SkyBlock attributes on every draw.
    private static final Cache<CustomData, String> IDS = CacheBuilder.newBuilder().weakKeys().maximumSize(512).build();
    private static volatile Rules active = new Rules(Map.of(), Map.of());

    private ExternalItemModels() {}

    public static void register() {
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(
                Identifier.fromNamespaceAndPath(NS, "external_items"), (ResourceManagerReloadListener) ExternalItemModels::reload);
    }

    private static void reload(ResourceManager manager) {
        Map<String, Identifier> base = new HashMap<>(), skyBlock = new HashMap<>();
        Map<String, Integer> order = new HashMap<>();
        manager.listPacks().forEachOrdered(p -> order.put(p.packId(), order.size()));
        manager.listResources("items/overrides", id -> NS.equals(id.getNamespace()) && id.getPath().endsWith(".json"))
                .forEach((id, resource) -> {
                    String source = resource.sourcePackId();
                    if (!source.startsWith("file/") || !ExternalPack.hasSuffix(source)) return;
                    String path = id.getPath().substring(FOLDER.length(), id.getPath().length() - 5);
                    String[] parts = path.split("/", 2);
                    if (parts.length != 2 || !parts[1].matches("[a-z0-9_]+")) return;
                    String name = parts[1];
                    Identifier model = Identifier.fromNamespaceAndPath(NS, "overrides/" + path);
                    if ("skyblock".equals(parts[0])) {
                        skyBlock.put(name.toUpperCase(Locale.ROOT), model);
                    } else if ("minecraft".equals(parts[0]) && !"paper".equals(name)) {
                        // A higher-priority normal pack can still own this item.
                        for (String key : new String[]{"items/" + name + ".json", "models/item/" + name + ".json",
                                "textures/item/" + name + ".png"}) {
                            var winner = manager.getResource(Identifier.withDefaultNamespace(key));
                            if (winner.isPresent() && order.getOrDefault(winner.get().sourcePackId(), -1)
                                    > order.getOrDefault(source, -1)) return;
                        }
                        base.put(name, model);
                    }
                });
        active = new Rules(Map.copyOf(base), Map.copyOf(skyBlock));
    }

    public static Identifier resolve(Identifier original, ItemStack stack) {
        Rules rules = active;
        if (original == null || rules.empty() || stack.is(Items.PAPER)) return original;
        Identifier item = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!"minecraft".equals(item.getNamespace())) return original;
        var data = stack.get(DataComponents.CUSTOM_DATA);
        String id = data != null && !rules.skyBlock().isEmpty()
                ? IDS.asMap().computeIfAbsent(data, ignored -> SkyBlockItemData.itemId(stack)) : "";
        return rules.resolve(original, item.getPath(), id);
    }

    record Rules(Map<String, Identifier> base, Map<String, Identifier> skyBlock) {
        boolean empty() {
            return base.isEmpty() && skyBlock.isEmpty();
        }

        Identifier resolve(Identifier original, String item, String id) {
            if ("paper".equals(item)) return original;
            Identifier special = skyBlock.get(id);
            if (special != null) return special;
            if (!"minecraft".equals(original.getNamespace()) || !original.getPath().equals(item)) return original;
            return base.getOrDefault(item, original);
        }
    }
}
