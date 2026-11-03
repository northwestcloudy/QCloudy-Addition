package cloudy.autume.addition.dungeon;

import net.minecraft.world.inventory.ContainerInput;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class TerminalMiddleClickTest {
    private static final List<String> F7 = List.of("SKYBLOCK", "⏣ The Catacombs (F7)");
    private static final List<String> M7 = List.of("SKYBLOCK", "⏣ The Catacombs (M7)");

    @Test
    void recognizesEachOfTheFiveSupportedTerminalTitlesAndItsRealContainerSize() {
        for (Terminal terminal : supported()) {
            assertEquals(terminal.type(), TerminalMiddleClick.terminalType(
                    terminal.title(), terminal.slots()), terminal.title());
            assertTrue(TerminalMiddleClick.shouldConvert(context(terminal, F7)), terminal.title());
        }
    }

    @Test
    void supportsTheSameFiveTerminalTypesOnMasterModeSeven() {
        for (Terminal terminal : supported()) {
            assertTrue(TerminalMiddleClick.shouldConvert(context(terminal, M7)), terminal.title());
        }
    }

    @Test
    void identifiesSelectColorButNeverConvertsIt() {
        for (String title : List.of("Select all the BLUE items!", "Select all the RED items!",
                "Select all the LIGHT BLUE items!")) {
            Terminal terminal = new Terminal(title, 54, TerminalMiddleClick.TerminalType.COLOR);
            assertEquals(TerminalMiddleClick.TerminalType.COLOR,
                    TerminalMiddleClick.terminalType(title, 54));
            assertFalse(TerminalMiddleClick.shouldConvert(context(terminal, F7)), title);
            assertFalse(TerminalMiddleClick.shouldConvert(context(terminal, M7)), title);
        }
    }

    @Test
    void sameColorIsNotExcludedByTheSelectColorException() {
        Terminal terminal = new Terminal("Change all to same color!", 45,
                TerminalMiddleClick.TerminalType.SAME_COLOR);
        assertTrue(TerminalMiddleClick.shouldConvert(context(terminal, F7)));
    }

    @Test
    void acceptsTheNameTerminalWithDifferentRequestedLetters() {
        for (String letter : List.of("A", "Z", "a")) {
            String title = "What starts with: '" + letter + "'?";
            assertEquals(TerminalMiddleClick.TerminalType.NAME,
                    TerminalMiddleClick.terminalType(title, 45));
        }
    }

    @Test
    void stripsFormattingCodesWithoutChangingTheTitleMeaning() {
        assertEquals(TerminalMiddleClick.TerminalType.ORDER,
                TerminalMiddleClick.terminalType("§aClick in order!§r", 36));
        assertEquals(TerminalMiddleClick.TerminalType.COLOR,
                TerminalMiddleClick.terminalType("§eSelect all the BLUE items!", 54));
    }

    @Test
    void rejectsTheRightTitleInAContainerWithTheWrongSize() {
        for (Terminal terminal : supported()) {
            for (int slots : List.of(9, 27, 36, 45, 54, 90)) {
                if (slots == terminal.slots()) continue;
                assertEquals(TerminalMiddleClick.TerminalType.NONE,
                        TerminalMiddleClick.terminalType(terminal.title(), slots),
                        terminal.title() + " / " + slots);
            }
        }
    }

    @Test
    void rejectsPrefixesSuffixesAndLookalikeUnrelatedMenuTitles() {
        for (String title : List.of("Terminal", "Color", "Same Color", "Order",
                "Party Finder", "Group Builder", "Click in order! extra",
                "Warning: Click in order!", "Change all to same colour!",
                "What starts with: 'AB'?", "What starts with: A?")) {
            for (int slots : List.of(36, 45, 54)) {
                assertEquals(TerminalMiddleClick.TerminalType.NONE,
                        TerminalMiddleClick.terminalType(title, slots), title);
            }
        }
    }

    @Test
    void acceptsOnlyCurrentSeventhFloorLocationEvidence() {
        assertTrue(TerminalMiddleClick.isSeventhFloor(F7));
        assertTrue(TerminalMiddleClick.isSeventhFloor(M7));
        assertTrue(TerminalMiddleClick.isSeventhFloor(List.of("The Catacombs (F7)")));
        assertTrue(TerminalMiddleClick.isSeventhFloor(List.of("The Catacombs (M7)")));
    }

    @Test
    void readsTheKnownLocationMarkersAndColorFormatting() {
        for (String marker : List.of("⏣", "\uE067", "\uE020", "ф")) {
            assertTrue(TerminalMiddleClick.isSeventhFloor(
                    List.of("§7" + marker + " §cThe Catacombs §7(F7)")), marker);
        }
    }

    @Test
    void doesNotUsePartyFinderQueueOrArbitraryFloorMentionsAsRunEvidence() {
        for (List<String> lines : List.of(
                List.of("Queued: The Catacombs", "Tier: Floor VII"),
                List.of("Queued: Master Mode The Catacombs", "Tier: Floor VII"),
                List.of("F7"), List.of("M7"),
                List.of("Party > Player: The Catacombs (F7)"),
                List.of("⏣ Dungeon Hub", "Selected Floor: F7"),
                List.of("Some text The Catacombs (F7)"))) {
            assertFalse(TerminalMiddleClick.isSeventhFloor(lines), lines.toString());
        }
    }

    @Test
    void refusesOtherFloorsAndUnknownCurrentLocations() {
        for (String floor : List.of("F1", "F6", "M1", "M6", "F8", "M8", "E")) {
            List<String> lines = List.of("SKYBLOCK", "⏣ The Catacombs (" + floor + ")");
            assertFalse(TerminalMiddleClick.isSeventhFloor(lines), floor);
            assertFalse(TerminalMiddleClick.shouldConvert(context(supported().getFirst(), lines)), floor);
        }
        assertFalse(TerminalMiddleClick.isSeventhFloor(List.of()));
        assertFalse(TerminalMiddleClick.isSeventhFloor(List.of("SKYBLOCK", "⏣ The Catacombs")));
    }

    @Test
    void conflictingLiveFloorRowsCannotAuthorizeConversion() {
        for (List<String> lines : List.of(
                List.of("⏣ The Catacombs (F7)", "⏣ The Catacombs (F6)"),
                List.of("⏣ The Catacombs (F7)", "⏣ The Catacombs (M7)"),
                List.of("⏣ The Catacombs (M7)", "⏣ The Catacombs (M6)"))) {
            assertFalse(TerminalMiddleClick.isSeventhFloor(lines), lines.toString());
            assertFalse(TerminalMiddleClick.shouldConvert(context(supported().getFirst(), lines)));
        }
    }

    @Test
    void repeatedIdenticalLocationRowsDoNotBecomeAFalseConflict() {
        assertTrue(TerminalMiddleClick.isSeventhFloor(
                List.of("⏣ The Catacombs (F7)", "The Catacombs (F7)")));
    }

    @Test
    void disabledToggleLeavesTheClickUnchanged() {
        var base = context(supported().getFirst(), F7);
        assertFalse(convert(base, false, true, 10, true, true, true,
                0, ContainerInput.PICKUP, false));
    }

    @Test
    void unconfirmedSkyBlockSessionCannotConvertTheClick() {
        var base = context(supported().getFirst(), F7);
        assertFalse(convert(base, true, false, 10, true, true, true,
                0, ContainerInput.PICKUP, false));
    }

    @Test
    void limitsConversionToARealSlotInsideTheUpperTerminalContainer() {
        var base = context(supported().getFirst(), F7);
        for (int slot : List.of(-999, -1, base.containerSlots(), base.containerSlots() + 35)) {
            assertFalse(convert(base, true, true, slot, true, true, true,
                    0, ContainerInput.PICKUP, false), Integer.toString(slot));
        }
        assertFalse(convert(base, true, true, 10, false, true, true,
                0, ContainerInput.PICKUP, false));
    }

    @Test
    void doesNotConvertAnEmptySlotOrAnItemCarriedByTheCursor() {
        var base = context(supported().getFirst(), F7);
        assertFalse(convert(base, true, true, 10, true, false, true,
                0, ContainerInput.PICKUP, false));
        assertFalse(convert(base, true, true, 10, true, true, false,
                0, ContainerInput.PICKUP, false));
    }

    @Test
    void rightMiddleAndOtherMouseButtonsRemainUnchanged() {
        var base = context(supported().getFirst(), F7);
        for (int button : List.of(-1, 1, 2, 3, 4)) {
            assertFalse(convert(base, true, true, 10, true, true, true,
                    button, ContainerInput.PICKUP, false), Integer.toString(button));
        }
    }

    @Test
    void onlyOrdinaryPickupInputIsEligible() {
        var base = context(supported().getFirst(), F7);
        for (ContainerInput input : ContainerInput.values()) {
            if (input == ContainerInput.PICKUP) continue;
            assertFalse(convert(base, true, true, 10, true, true, true,
                    0, input, false), input.name());
        }
    }

    @Test
    void shiftModifierRemainsUnchangedEvenIfAnInputIsReportedAsPickup() {
        var base = context(supported().getFirst(), F7);
        assertFalse(convert(base, true, true, 10, true, true, true,
                0, ContainerInput.PICKUP, true));
    }

    @Test
    void melodyMappingDoesNotChooseTheButtonOrTheTimingForThePlayer() {
        var terminal = new Terminal("Click the button on time!", 54,
                TerminalMiddleClick.TerminalType.MELODY);
        var base = context(terminal, F7);
        for (int slot : List.of(0, 16, 25, 34, 43, 53)) {
            assertTrue(convert(base, true, true, slot, true, true, true,
                    0, ContainerInput.PICKUP, false), Integer.toString(slot));
        }
    }

    private static TerminalMiddleClick.ClickContext context(Terminal terminal, List<String> lines) {
        return new TerminalMiddleClick.ClickContext(true, true, terminal.title(), terminal.slots(),
                lines, 10, true, true, true, 0, ContainerInput.PICKUP, false);
    }

    private static boolean convert(TerminalMiddleClick.ClickContext base,
                                   boolean enabled, boolean skyBlockConfirmed, int slotIndex,
                                   boolean containerSlot, boolean hasItem, boolean cursorEmpty,
                                   int button, ContainerInput input, boolean shiftDown) {
        return TerminalMiddleClick.shouldConvert(new TerminalMiddleClick.ClickContext(
                enabled, skyBlockConfirmed, base.title(), base.containerSlots(), base.scoreboardLines(),
                slotIndex, containerSlot, hasItem, cursorEmpty, button, input, shiftDown));
    }

    private static List<Terminal> supported() {
        return List.of(
                new Terminal("Click in order!", 36, TerminalMiddleClick.TerminalType.ORDER),
                new Terminal("What starts with: 'A'?", 45, TerminalMiddleClick.TerminalType.NAME),
                new Terminal("Correct all the panes!", 45, TerminalMiddleClick.TerminalType.PANES),
                new Terminal("Change all to same color!", 45, TerminalMiddleClick.TerminalType.SAME_COLOR),
                new Terminal("Click the button on time!", 54, TerminalMiddleClick.TerminalType.MELODY));
    }

    private record Terminal(String title, int slots, TerminalMiddleClick.TerminalType type) {
    }
}
