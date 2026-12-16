package cloudy.autume.addition.pack;

import cloudy.autume.addition.QCloudyAdditionClient;
import cloudy.autume.addition.compat.MinecraftClientCompat;
import cloudy.autume.addition.dungeon.TerminalMiddleClick;
import cloudy.autume.addition.inventory.SkyBlockItemData;
import cloudy.autume.addition.tracker.HypixelSessionTracker;
import cloudy.autume.addition.tracker.LocationTracker;
import com.google.gson.Gson;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TooltipDisplay;

import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Optional, pack-defined empty space in the upper grid of SkyBlock menus. */
public final class ExternalMenus {
    private static final Identifier DEFINITION = Identifier.fromNamespaceAndPath("qcloudy_addition", "menus/skyblock.json");
    private static final Identifier PANEL = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static volatile Rules active;

    private ExternalMenus() {}

    public interface View {
        boolean qca$blankSlot(Slot slot);
    }

    public static void register() {
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(DEFINITION,
                (ResourceManagerReloadListener) ExternalMenus::reload);
    }

    private static void reload(ResourceManager manager) {
        active = null;
        var definition = manager.getResource(DEFINITION).orElse(null);
        if (definition == null) return;
        String source = definition.sourcePackId();
        // Never stretch a different pack's background using these coordinates.
        if (!source.startsWith("file/") || !ExternalPack.hasSuffix(source)
                || manager.getResource(PANEL).filter(r -> source.equals(r.sourcePackId())).isEmpty()) return;
        try (var reader = definition.openAsReader()) {
            active = new Gson().fromJson(reader, Rules.class);
        } catch (IOException | RuntimeException e) {
            QCloudyAdditionClient.LOGGER.warn("Ignoring invalid menu definition in {}", source, e);
        }
    }

    /** Pack opt-in. These are protections and content clues, not a catalogue of menu names. */
    record Automatic(List<String> keepGrid, List<String> keepEmpty, List<String> buttonHints,
                     List<String> inputHints, Map<String, Set<String>> hiddenPanes) {
        Automatic {
            keepGrid = phrases(keepGrid);
            keepEmpty = phrases(keepEmpty);
            buttonHints = phrases(buttonHints);
            inputHints = phrases(inputHints);
            var filters = new HashMap<String, Set<String>>();
            hiddenPanes.forEach((pattern, ids) -> {
                if (!ids.stream().allMatch(Rules::paneId)) throw new IllegalArgumentException("Invalid hidden pane");
                filters.put(pattern.toLowerCase(Locale.ROOT), Set.copyOf(ids));
            });
            hiddenPanes = Map.copyOf(filters);
        }

        Set<String> hiddenPanesFor(String title) {
            String lower = title.toLowerCase(Locale.ROOT);
            var ids = new HashSet<String>();
            hiddenPanes.forEach((pattern, panes) -> {
                if (matches(List.of(pattern), lower)) ids.addAll(panes);
            });
            return ids;
        }

        private static List<String> phrases(List<String> values) {
            return values.stream().map(s -> s.toLowerCase(Locale.ROOT)).filter(s -> !s.isBlank()).distinct().toList();
        }

        // Only edge wildcards are supported. No pack-supplied regex.
        static boolean matches(List<String> rules, String title) {
            for (String rule : rules) {
                if (rule.length() > 2 && rule.startsWith("*") && rule.endsWith("*")) {
                    if (title.contains(rule.substring(1, rule.length() - 1))) return true;
                    continue;
                }
                if (rule.endsWith("*") && title.startsWith(rule.substring(0, rule.length() - 1))
                        || rule.startsWith("*") && title.endsWith(rule.substring(1))
                        || title.equals(rule)) return true;
            }
            return false;
        }
    }

    record Rules(int backgroundColumn, Set<String> fillerPanes, Map<String, String> navigation,
                 Map<String, Integer> displayOnly, Automatic automatic) {
        Rules {
            fillerPanes = Set.copyOf(fillerPanes);
            navigation = Map.copyOf(navigation);
            displayOnly = displayOnly == null ? Map.of() : Map.copyOf(displayOnly);
            if (backgroundColumn < 1 || backgroundColumn > 6 || fillerPanes.isEmpty()
                    || !fillerPanes.stream().allMatch(Rules::paneId)
                    || displayOnly.values().stream().anyMatch(rows -> rows < 1 || rows > 6)) {
                throw new IllegalArgumentException("Invalid menu rule");
            }
        }

        private static boolean paneId(String id) {
            return id.matches("minecraft:[a-z_]+_stained_glass_pane");
        }

        boolean isFiller(ItemStack stack, String id, String name, boolean named, boolean hidden) {
            if (stack.getCount() != 1 || stack.hasFoil()) return false;
            // A hidden tooltip may leave the client-localized default item name in place.
            if (!name.isEmpty() && (named || !hidden)) return false;
            if (!hidden && !fillerPanes.contains(id)) return false;
            var lore = stack.get(DataComponents.LORE);
            if (lore != null && lore.lines().stream().anyMatch(line -> !plain(line.getString()).isEmpty())) return false;
            return !stack.has(DataComponents.CUSTOM_DATA) || SkyBlockItemData.itemId(stack).isEmpty();
        }

        long mask(String title, int rows, Evidence evidence) {
            if (TerminalMiddleClick.isTerminal(title, rows * 9)) return 0;
            if (automatic == null) {
                // Keep the original explicit opt-in semantics of existing third-party packs.
                if (!evidence.navigation) return 0;
                return displayOnly.getOrDefault(title, 0) == rows ? evidence.fillers | evidence.empty : evidence.fillers;
            }
            String lower = title.toLowerCase(Locale.ROOT);
            if (Automatic.matches(automatic.keepGrid, lower)) return 0;
            // An explicitly hidden decoration can be removed on its own, even without navigation.
            if (!evidence.isMenu()) return evidence.hidden;
            if (evidence.input || Automatic.matches(automatic.keepEmpty, lower)) return evidence.fillers;
            return evidence.fillers | evidence.empty;
        }
    }

    static final class Evidence {
        long fillers, empty, hidden;
        boolean navigation, action, input;
        int buttons, otherItems;

        boolean isMenu() {
            return navigation || action || Long.bitCount(hidden) >= 2 && otherItems > 0
                    || buttons > 0 && (Long.bitCount(fillers) >= 2
                    || buttons >= 2 && otherItems == 0);
        }

        void inspect(Rules rules, Set<String> hiddenPanes, int index, ItemStack stack) {
            if (stack.isEmpty()) {
                empty |= 1L << index;
                return;
            }
            String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
            boolean named = stack.has(DataComponents.CUSTOM_NAME) || stack.hasNonDefault(DataComponents.ITEM_NAME);
            String name = plain(stack.getHoverName().getString());
            if (name.equals(rules.navigation.get(id))) navigation = true;
            boolean noTooltip = hiddenPanes.contains(id)
                    && stack.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT).hideTooltip();
            if (rules.isFiller(stack, id, name, named, noTooltip)) {
                fillers |= 1L << index;
                if (noTooltip) hidden |= 1L << index;
                return;
            }
            Automatic auto = rules.automatic;
            if (auto == null) return;
            if (named && !name.isEmpty() && (!stack.has(DataComponents.CUSTOM_DATA)
                    || SkyBlockItemData.itemId(stack).isEmpty())) buttons++;
            else otherItems++;
            var lore = stack.get(DataComponents.LORE);
            if (lore == null) return;
            for (var component : lore.lines()) {
                String line = plain(component.getString()).toLowerCase(Locale.ROOT);
                if (!action && auto.buttonHints.stream().anyMatch(line::startsWith)) action = true;
                if (!input && auto.inputHints.stream().anyMatch(line::contains)) input = true;
                if (action && input) break;
            }
        }
    }

    /** Per-screen snapshots avoid re-parsing all item names and lore on every frame. */
    public static final class Layout {
        private final ItemStack[] slots = new ItemStack[54];
        private Rules previous;
        private String title;
        private long mask;

        long update(ContainerScreen screen, Rules rules, int rows) {
            var menu = screen.getMenu();
            String current = plain(screen.getTitle().getString());
            boolean changed = previous != rules || !current.equals(title);
            for (int i = 0; i < rows * 9; i++) {
                Slot slot = menu.slots.get(i);
                if (slot.index != i || slot.container != menu.getContainer()
                        || slot.x != 8 + i % 9 * 18 || slot.y != 18 + i / 9 * 18) {
                    previous = null;
                    return 0;
                }
                ItemStack stack = slot.getItem();
                if (slots[i] == null || !ItemStack.matches(slots[i], stack)) {
                    slots[i] = stack.copy();
                    changed = true;
                }
            }
            if (changed) {
                var evidence = new Evidence();
                Set<String> panes = rules.automatic == null ? Set.of() : rules.automatic.hiddenPanesFor(current);
                for (int i = 0; i < rows * 9; i++) evidence.inspect(rules, panes, i, slots[i]);
                mask = rules.mask(current, rows, evidence);
                previous = rules;
                title = current;
            }
            return mask;
        }
    }

    static String plain(String text) {
        return ChatFormatting.stripFormatting(text).replace('\u00a0', ' ').replace("\u200b", "").strip();
    }

    public static long draw(ContainerScreen screen, GuiGraphicsExtractor graphics, Layout layout) {
        Rules rules = active;
        if (rules == null || !LocationTracker.isSkyBlock()
                || HypixelSessionTracker.hasAuthoritativeLocation() && !HypixelSessionTracker.isSkyBlockConfirmed()) return 0;
        var client = Minecraft.getInstance();
        var menu = screen.getMenu();
        if (MinecraftClientCompat.screen(client) != screen || client.player == null
                || client.player.containerMenu != menu) return 0;
        int rows = menu.getRowCount();
        if (rows < 1 || rows > 6) return 0;
        long mask = layout.update(screen, rules, rows);
        if (mask != 0) drawPanel(graphics, (screen.width - 176) / 2, (screen.height - 114 - rows * 18) / 2,
                rows, rules.backgroundColumn, mask);
        return mask;
    }

    // Split each row into runs. Sample the pack's clear margin in place of the
    // decorated cells, preserving the original transparency and vertical shading.
    private static void drawPanel(GuiGraphicsExtractor g, int x, int y, int rows, int column, long mask) {
        g.blit(RenderPipelines.GUI_TEXTURED, PANEL, x, y, 0, 0, 176, 17, 256, 256);
        for (int row = 0; row < rows; row++) {
            int v = 17 + row * 18;
            int bits = (int) (mask >>> (row * 9)) & 511;
            int start = 0;
            while (bits != 0) {
                int cell = Integer.numberOfTrailingZeros(bits);
                int count = Integer.numberOfTrailingZeros(~(bits >>> cell));
                int u = 7 + cell * 18;
                g.blit(RenderPipelines.GUI_TEXTURED, PANEL, x + start, y + v, start, v, u - start, 18, 256, 256);
                g.blit(RenderPipelines.GUI_TEXTURED, PANEL, x + u, y + v, column, v, count * 18, 18, 1, 18, 256, 256);
                start = u + count * 18;
                bits &= -1 << (cell + count);
            }
            g.blit(RenderPipelines.GUI_TEXTURED, PANEL, x + start, y + v, start, v, 176 - start, 18, 256, 256);
        }
        g.blit(RenderPipelines.GUI_TEXTURED, PANEL, x, y + 17 + rows * 18, 0, 126, 176, 96, 256, 256);
    }
}
