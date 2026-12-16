package cloudy.autume.addition.dungeon;

import cloudy.autume.addition.compat.MinecraftClientCompat;
import cloudy.autume.addition.config.ConfigManager;
import cloudy.autume.addition.tracker.HypixelSessionTracker;
import cloudy.autume.addition.tracker.LocationTracker;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;

import java.util.List;
import java.util.regex.Pattern;

/** One-to-one conversion of a player's ordinary left click in live F7/M7 terminals. */
public final class TerminalMiddleClick {
    private static final Pattern STARTS_WITH = Pattern.compile("^What starts with: '\\w'\\?$");
    private static final Pattern SELECT_COLOR = Pattern.compile("^Select all the [\\w ]+ items!$");
    private static final Pattern FLOOR_LOCATION = Pattern.compile(
            "^(?:[\\uE067⏣\\uE020ф]\\s*)?The Catacombs \\(([FM][1-7])\\)$");

    private TerminalMiddleClick() {
    }

    public static boolean shouldConvert(AbstractContainerScreen<?> screen, Slot slot,
                                        int slotId, int button, ContainerInput input, boolean shiftDown) {
        if (!ConfigManager.get().dungeons.terminalMiddleClick
                || !HypixelSessionTracker.isSkyBlockConfirmed()
                || button != 0 || input != ContainerInput.PICKUP || shiftDown) return false;
        Minecraft client = Minecraft.getInstance();
        if (client == null || client.player == null || client.level == null
                || client.gameMode == null || screen == null || slot == null
                || MinecraftClientCompat.screen(client) != screen
                || !(screen.getMenu() instanceof ChestMenu menu)
                || client.player.containerMenu != menu) return false;

        int containerSlots = menu.getRowCount() * 9;
        TerminalType type = terminalType(screen.getTitle().getString(), containerSlots);
        if (type == TerminalType.NONE || type == TerminalType.COLOR) return false;
        boolean containerSlot = slotId >= 0 && slotId < containerSlots
                && slot.index == slotId && menu.slots.get(slotId) == slot
                && slot.container == menu.getContainer();
        return shouldConvert(new ClickContext(ConfigManager.get().dungeons.terminalMiddleClick,
                HypixelSessionTracker.isSkyBlockConfirmed(), screen.getTitle().getString(),
                containerSlots, LocationTracker.liveScoreboardLines(client), slotId, containerSlot,
                slot.hasItem(), menu.getCarried().isEmpty(), button, input, shiftDown));
    }

    static boolean shouldConvert(ClickContext context) {
        if (context == null || !context.enabled() || !context.skyBlockConfirmed()
                || context.button() != 0 || context.input() != ContainerInput.PICKUP
                || context.shiftDown() || !context.cursorEmpty() || !context.hasItem()
                || !context.containerSlot() || context.slotIndex() < 0
                || context.slotIndex() >= context.containerSlots()) return false;
        TerminalType type = terminalType(context.title(), context.containerSlots());
        return type != TerminalType.NONE && type != TerminalType.COLOR
                && isSeventhFloor(context.scoreboardLines());
    }

    public static boolean isTerminal(String title, int containerSlots) {
        return terminalType(title, containerSlots) != TerminalType.NONE;
    }

    static TerminalType terminalType(String rawTitle, int containerSlots) {
        String title = plain(rawTitle);
        TerminalType type = switch (title) {
            case "Click in order!" -> TerminalType.ORDER;
            case "Correct all the panes!" -> TerminalType.PANES;
            case "Change all to same color!" -> TerminalType.SAME_COLOR;
            case "Click the button on time!" -> TerminalType.MELODY;
            default -> STARTS_WITH.matcher(title).matches() ? TerminalType.NAME
                    : SELECT_COLOR.matcher(title).matches() ? TerminalType.COLOR : TerminalType.NONE;
        };
        return type.containerSlots == containerSlots ? type : TerminalType.NONE;
    }

    /** Uses current visible floor evidence, never a retained Party Finder selection. */
    static boolean isSeventhFloor(Iterable<String> scoreboardLines) {
        if (scoreboardLines == null) return false;
        String observed = null;
        for (String raw : scoreboardLines) {
            var matcher = FLOOR_LOCATION.matcher(plain(raw));
            if (!matcher.matches()) continue;
            String floor = matcher.group(1);
            if (!floor.equals("F7") && !floor.equals("M7")) return false;
            if (observed != null && !observed.equals(floor)) return false;
            observed = floor;
        }
        return observed != null;
    }

    private static String plain(String value) {
        String stripped = ChatFormatting.stripFormatting(value == null ? "" : value);
        return stripped == null ? "" : stripped.replace('\u00a0', ' ').trim();
    }

    enum TerminalType {
        ORDER(36), NAME(45), PANES(45), SAME_COLOR(45), MELODY(54), COLOR(54), NONE(0);

        private final int containerSlots;

        TerminalType(int containerSlots) {
            this.containerSlots = containerSlots;
        }
    }

    record ClickContext(boolean enabled, boolean skyBlockConfirmed, String title, int containerSlots,
                        List<String> scoreboardLines, int slotIndex, boolean containerSlot,
                        boolean hasItem, boolean cursorEmpty, int button, ContainerInput input,
                        boolean shiftDown) {
    }
}
