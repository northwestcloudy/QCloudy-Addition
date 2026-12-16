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

import java.io.IOException;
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

    record Rules(int backgroundColumn, Set<String> fillerPanes, Map<String, String> navigation,
                 Map<String, Integer> displayOnly) {
        Rules {
            fillerPanes = Set.copyOf(fillerPanes);
            navigation = Map.copyOf(navigation);
            displayOnly = Map.copyOf(displayOnly);
            if (backgroundColumn < 1 || backgroundColumn > 6 || fillerPanes.isEmpty()
                    || !fillerPanes.stream().allMatch(id -> id.matches("minecraft:[a-z_]+_stained_glass_pane"))
                    || displayOnly.values().stream().anyMatch(rows -> rows < 1 || rows > 6)) {
                throw new IllegalArgumentException("Invalid menu rule");
            }
        }

        boolean isFiller(ItemStack stack, String id) {
            if (!fillerPanes.contains(id) || stack.getCount() != 1 || stack.hasFoil()
                    || !plain(stack.getHoverName().getString()).isEmpty()) return false;
            var lore = stack.get(DataComponents.LORE);
            if (lore != null && lore.lines().stream().anyMatch(line -> !plain(line.getString()).isEmpty())) return false;
            return !stack.has(DataComponents.CUSTOM_DATA) || SkyBlockItemData.itemId(stack).isEmpty();
        }

        long mask(String title, int rows, boolean hasNavigation, long fillers, long empty) {
            // A renamed chest or a menu still waiting for contents can have the same title and size.
            if (!hasNavigation || TerminalMiddleClick.isTerminal(title, rows * 9)) return 0;
            if (displayOnly.getOrDefault(title, 0) == rows) return fillers | empty;
            // Other menus can have real input slots. Never remove their empty frames.
            return fillers;
        }
    }

    static String plain(String text) {
        return ChatFormatting.stripFormatting(text).replace('\u00a0', ' ').replace("\u200b", "").strip();
    }

    public static long draw(ContainerScreen screen, GuiGraphicsExtractor graphics) {
        Rules rules = active;
        if (rules == null || !LocationTracker.isSkyBlock()
                || HypixelSessionTracker.hasAuthoritativeLocation() && !HypixelSessionTracker.isSkyBlockConfirmed()) return 0;
        var client = Minecraft.getInstance();
        var menu = screen.getMenu();
        if (MinecraftClientCompat.screen(client) != screen || client.player == null
                || client.player.containerMenu != menu) return 0;
        int rows = menu.getRowCount();
        if (rows < 1 || rows > 6) return 0;
        long fillers = 0, empty = 0;
        boolean navigation = false;
        for (int i = 0; i < rows * 9; i++) {
            Slot slot = menu.slots.get(i);
            if (slot.index != i || slot.container != menu.getContainer()
                    || slot.x != 8 + i % 9 * 18 || slot.y != 18 + i / 9 * 18) return 0;
            var stack = slot.getItem();
            if (stack.isEmpty()) {
                empty |= 1L << i;
                continue;
            }
            String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
            String name = rules.navigation.get(id);
            if (name != null && name.equals(plain(stack.getHoverName().getString()))) navigation = true;
            if (rules.isFiller(stack, id)) fillers |= 1L << i;
        }
        long mask = rules.mask(plain(screen.getTitle().getString()), rows, navigation, fillers, empty);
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
