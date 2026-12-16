package cloudy.autume.addition.pack;

import cloudy.autume.addition.inventory.SkyBlockItemData;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/** Resolve local visuals by registry ID without rewriting the incoming stack or its components. */
public final class ExternalItemModels {
    private static final String FOLDER = "items/overrides/";
    private static final String NS = "qcloudy_addition";
    // Stack data is immutable. Avoid copying a large bag of SkyBlock attributes on every draw.
    private static final Cache<CustomData, String> IDS = CacheBuilder.newBuilder().weakKeys().maximumSize(512).build();
    private static final Cache<ItemLore, Boolean> DRILL_LORE = CacheBuilder.newBuilder().weakKeys().maximumSize(512).build();
    private static final Pattern DRILL_TYPE = Pattern.compile(
            "(?:[a-z] )?(?:COMMON|UNCOMMON|RARE|EPIC|LEGENDARY|MYTHIC|DIVINE|(?:VERY )?SPECIAL) DRILL(?: [a-z])?");
    private static final Pattern DRILL_ID = Pattern.compile("(?:[A-Z0-9_]+_)?DRILL(?:_[0-9]+)?");
    private static volatile Rules active = new Rules(Map.of(), Map.of());

    private ExternalItemModels() {}

    public static void register() {
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(
                Identifier.fromNamespaceAndPath(NS, "external_items"), new SimplePreparableReloadListener<Rules>() {
                    @Override
                    protected Rules prepare(ResourceManager manager, ProfilerFiller profiler) {
                        return load(manager);
                    }

                    @Override
                    protected void apply(Rules rules, ResourceManager manager, ProfilerFiller profiler) {
                        active = rules;
                    }
                });
    }

    private static Rules load(ResourceManager manager) {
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
                    } else if ("minecraft".equals(parts[0]) && !preserveItem(name)) {
                        // A higher-priority normal pack can still own this item.
                        for (String key : new String[]{"items/" + name + ".json", "models/item/" + name + ".json",
                                "textures/item/" + name + ".png"}) {
                            var winner = manager.getResource(Identifier.withDefaultNamespace(key));
                            if (winner.isPresent() && order.getOrDefault(winner.get().sourcePackId(), -1)
                                    > order.getOrDefault(source, -1)) {
                                // Let Minecraft resolve the higher pack by the actual item ID, too.
                                model = Identifier.withDefaultNamespace(name);
                                break;
                            }
                        }
                        base.put(name, model);
                    }
                });
        return new Rules(Map.copyOf(base), Map.copyOf(skyBlock), ItemModelStates.load(manager, base));
    }

    public static Identifier resolve(Identifier original, ItemStack stack, ItemDisplayContext context, ItemOwner owner) {
        Rules rules = active;
        if (original == null || rules.empty() || stack.isEmpty()) return original;
        Identifier item = BuiltInRegistries.ITEM.getKey(stack.getItem());
        // Menu icons often carry large metadata blobs. Skip them before parsing any NBT.
        if (preserveItem(item.getPath())) return original;
        var data = stack.get(DataComponents.CUSTOM_DATA);
        String id = data == null ? "" : IDS.asMap().computeIfAbsent(data, ignored -> SkyBlockItemData.itemId(stack));
        if (id.isEmpty()) {
            var lore = stack.get(DataComponents.LORE);
            if (lore != null && DRILL_LORE.asMap().computeIfAbsent(lore, ExternalItemModels::hasDrillType)) return original;
        }
        // BreakingItemParticle uses GROUND without an owner. A dropped ItemEntity has an owner here.
        boolean effect = owner instanceof Display.ItemDisplay || owner instanceof ArmorStand
                || owner instanceof Projectile || context == ItemDisplayContext.GROUND && owner == null;
        return rules.resolve(original, item, id, effect, stack.has(DataComponents.PROFILE));
    }

    private static boolean hasDrillType(ItemLore lore) {
        var lines = lore.lines();
        for (int i = lines.size() - 1; i >= 0; i--) {
            String line = lines.get(i).getString();
            if (line.contains("DRILL") && DRILL_TYPE.matcher(ChatFormatting.stripFormatting(line).strip()).matches()) {
                return true;
            }
        }
        return false;
    }

    private static boolean preserveItem(String name) {
        return switch (name) {
            case "paper", "arrow", "spectral_arrow", "tipped_arrow" -> true;
            default -> false;
        };
    }

    private static boolean preserveSkyBlockItem(String id) {
        // A socketed item has its own ID. Its runes attribute does not make it a rune.
        return id.equals("RUNE") || id.equals("UNIQUE_RUNE")
                || id.equals("ARROW") || id.endsWith("_ARROW")
                || (id.contains("DRILL") && DRILL_ID.matcher(id).matches());
    }

    private static boolean preserveModel(Identifier model) {
        if (model == null) return false;
        // These stacks carry a visual, not the item to draw. Rune effects can arrive
        // without a SkyBlock ID and use dyed leather boots for the model's tint.
        return switch (model.getNamespace()) {
            case "hypixel_skyblock" -> model.getPath().startsWith("item/cosmetic/");
            case NS -> model.getPath().startsWith("shards/");
            default -> false;
        };
    }

    record Rules(Map<String, Identifier> base, Map<String, Identifier> skyBlock,
                 Map<Identifier, Set<String>> states) {
        Rules(Map<String, Identifier> base, Map<String, Identifier> skyBlock) {
            this(base, skyBlock, Map.of());
        }

        boolean empty() {
            return base.isEmpty() && skyBlock.isEmpty();
        }

        Identifier resolve(Identifier original, Identifier item, String id) {
            return resolve(original, item, id, false, false);
        }

        Identifier resolve(Identifier original, Identifier item, String id, boolean effect, boolean profile) {
            if (original == null) return null;
            if (!"minecraft".equals(item.getNamespace()) || preserveItem(item.getPath()) || preserveSkyBlockItem(id)) return original;
            if (preserveModel(original)) return original;
            Identifier special = skyBlock.get(id);
            if (special != null) return special;
            Identifier replacement = base.get(item.getPath());
            if (replacement == null || profile && item.getPath().equals("player_head")) return original;
            if (!original.equals(item)) {
                // An ID-less stack can be a map, menu icon or particle. Never infer its
                // appearance from the material used to carry the explicit model.
                if (id.isEmpty() || effect || isCarrier(item.getPath())) return original;
                if (!original.getNamespace().equals("minecraft") && !original.getNamespace().equals("hypixel_skyblock"))
                    return original;
                Set<String> needed = states.get(original);
                if (needed != null && !states.getOrDefault(replacement, Set.of()).containsAll(needed)) return original;
            }
            return replacement;
        }

        private static boolean isCarrier(String item) {
            return switch (item) {
                case "player_head", "armor_stand", "carrot_on_a_stick", "warped_fungus_on_a_stick",
                        "map", "filled_map", "book", "barrier", "item_frame", "glow_item_frame" -> true;
                default -> item.endsWith("_spawn_egg") || item.startsWith("music_disc_");
            };
        }
    }
}
