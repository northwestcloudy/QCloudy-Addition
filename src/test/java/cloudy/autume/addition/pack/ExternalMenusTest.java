package cloudy.autume.addition.pack;

import cloudy.autume.addition.pack.ExternalMenus.Automatic;
import cloudy.autume.addition.pack.ExternalMenus.Evidence;
import cloudy.autume.addition.pack.ExternalMenus.Rules;
import com.google.gson.Gson;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

final class ExternalMenusTest {
    private static final Set<String> PANES = Set.of("minecraft:black_stained_glass_pane");
    private static final Map<String, String> NAVIGATION = Map.of("minecraft:barrier", "Close");
    private static final Rules LEGACY = new Rules(4, PANES, NAVIGATION,
            Map.of("SkyBlock Menu", 6, "Bank", 4), null);
    private static final Rules AUTO = new Rules(4, PANES, NAVIGATION, null, new Automatic(
            List.of("Chest", "Ender Chest*", "* Backpack", "Large Backpack (Slot #*"),
            List.of("Reforge Item", "Craft Item", "Anvil", "Trade with *"),
            List.of("Click to "), List.of("place an item"), Map.of("*", PANES)));

    private static Evidence cells(long fillers, long empty) {
        var evidence = new Evidence();
        evidence.fillers = fillers;
        evidence.empty = empty;
        return evidence;
    }

    @Test
    void legacyPacksStillRequireNavigationAndAnExactDisplayMenuToHideTrueEmptySlots() {
        var menu = cells(1L << 53 | 1L << 5, 1L << 8);
        menu.navigation = true;
        assertEquals(menu.fillers | menu.empty, LEGACY.mask("SkyBlock Menu", 6, menu));
        var bank = cells(1, 2);
        bank.navigation = true;
        assertEquals(3L, LEGACY.mask(ExternalMenus.plain("§6Bank\u00a0"), 4, bank));
        assertEquals(1L, LEGACY.mask("Bank", 5, bank));
        assertEquals(1L, LEGACY.mask("Bank Account", 4, bank));
        assertEquals(1L, LEGACY.mask("Reforge Item", 6, bank));
        assertEquals("", ExternalMenus.plain("§8 \u200b\u00a0"));
        bank.navigation = false;
        bank.action = true;
        assertEquals(0, LEGACY.mask("Bank", 4, bank));
    }

    @Test
    void aTitleAloneNeverHidesSlotsWhileLoadingOrInARenamedChest() {
        for (var rules : List.of(LEGACY, AUTO)) {
            assertEquals(0, rules.mask("SkyBlock Menu", 6, cells(0, (1L << 54) - 1)));
            assertEquals(0, rules.mask("SkyBlock Menu", 6, cells(1L << 14, 1L << 53)));
            assertEquals(0, rules.mask("Bank", 4, cells(1, 2)));
        }
    }

    @Test
    void automaticMenusAcceptUnlistedTitlesAndAllChestHeightsWithoutNavigation() {
        for (int rows = 1; rows <= 6; rows++) {
            long last = 1L << (rows * 9 - 1);
            var menu = cells(last | 1L, 1L << 4);
            menu.buttons = 1;
            assertEquals(last | 17L, AUTO.mask("Expedition Perks (" + rows + "/6)", rows, menu));
            assertEquals(0, LEGACY.mask("Expedition Perks", rows, menu));
        }
    }

    @Test
    void menusWithoutDecorationCanUseNavigationAnActionOrButtonOnlyContent() {
        var menu = cells(0, 1L << 26);
        menu.navigation = true;
        assertEquals(menu.empty, AUTO.mask("Travel Options", 3, menu));
        assertEquals(0, LEGACY.mask("Travel Options", 3, menu));
        menu.navigation = false;
        menu.action = true;
        assertEquals(menu.empty, AUTO.mask("Artisan Requests", 3, menu));
        menu.action = false;
        menu.buttons = 2;
        assertEquals(menu.empty, AUTO.mask("New Destination", 3, menu));
    }

    @Test
    void scatteredItemsAndBlankPanesAloneAreNotMenus() {
        var box = cells(3, 4);
        box.otherItems = 3;
        assertEquals(0, AUTO.mask("Unrelated Container", 6, box));
        box.fillers = 1;
        box.buttons = 1;
        assertEquals(0, AUTO.mask("Arthur's Supplies", 5, box));
        box.fillers = 0;
        box.buttons = 2;
        assertEquals(0, AUTO.mask("Arthur's Supplies", 5, box));
    }

    @Test
    void storageProtectionsOverrideAllButtonEvidenceButDoNotMatchUnrelatedTitles() {
        var menu = cells(3, 4);
        menu.navigation = true;
        menu.action = true;
        menu.buttons = 3;
        for (var title : List.of("Chest", "ENDER CHEST (1/9)", "Large Backpack (Slot #3)", "Small Backpack")) {
            assertEquals(0, AUTO.mask(title, 6, menu), title);
        }
        assertEquals(7, AUTO.mask("Chest Upgrades", 6, menu));
        assertEquals(7, AUTO.mask("View Ender Chest", 6, menu));
    }

    @Test
    void inputHintsAndInputTitlesKeepEveryUsableSlot() {
        var menu = cells(3, 1L << 13 | 1L << 22);
        menu.action = true;
        for (var title : List.of("Reforge Item", "Craft Item", "ANVIL", "Trade with Alex")) {
            assertEquals(menu.fillers, AUTO.mask(title, 6, menu), title);
        }
        menu.input = true;
        assertEquals(menu.fillers, AUTO.mask("Unknown Workshop", 6, menu));
        menu.action = false;
        assertEquals(0, AUTO.mask("Unknown Workshop", 6, menu));
    }

    @Test
    void terminalsRemainUntouchedEvenWithNavigationAndActionEvidence() {
        var titles = List.of("Click in order!", "What starts with: 'A'?", "Correct all the panes!",
                "Change all to same color!", "Click the button on time!", "Select all the RED items!");
        int[] rows = {4, 5, 5, 5, 6, 6};
        var menu = cells(1, 2);
        menu.navigation = true;
        menu.action = true;
        for (var rules : List.of(LEGACY, AUTO)) {
            for (int i = 0; i < rows.length; i++) {
                assertEquals(0, rules.mask(titles.get(i), rows[i], menu), titles.get(i));
            }
        }
    }

    @Test
    void bothPackFormatsDeserializeWithOptionalFieldsOmitted() {
        var gson = new Gson();
        assertEquals(LEGACY, gson.fromJson(gson.toJson(LEGACY), Rules.class));
        var json = gson.toJsonTree(AUTO).getAsJsonObject();
        json.remove("displayOnly");
        assertEquals(AUTO, gson.fromJson(json, Rules.class));
    }

    @Test
    void packPhrasesIgnoreCaseDuplicatesAndBlanksAndTreatRegexSyntaxLiterally() {
        var options = new Automatic(List.of("Page (1)*", "Page .*"), List.of(),
                List.of("Click to ", "CLICK TO ", " "), List.of("", "Place An Item"), Map.of("*", PANES));
        assertEquals(List.of("click to "), options.buttonHints());
        assertEquals(List.of("place an item"), options.inputHints());
        assertTrue(Automatic.matches(options.keepGrid(), "page (1) rewards"));
        assertFalse(Automatic.matches(options.keepGrid(), "page 1 rewards"));
    }

    @Test
    void individualTooltipHiddenPanesNeedNeitherTitlesNorButtonsButColoredPanesAreScoped() {
        var rules = new Automatic(List.of(), List.of(), List.of(), List.of(),
                Map.of("*", PANES, "Bazaar*", Set.of("minecraft:cyan_stained_glass_pane")));
        assertEquals(PANES, rules.hiddenPanesFor("Unknown"));
        assertEquals(2, rules.hiddenPanesFor("Bazaar ➜ Mining").size());
        var only = cells(17, 0xff00);
        only.hidden = 16;
        assertEquals(16, AUTO.mask("Any Future Menu", 5, only));
        assertEquals(0, AUTO.mask("Ender Chest (1/9)", 6, only));
        assertEquals(0, AUTO.mask("Click in order!", 4, only));
        assertTrue(Automatic.matches(List.of("*backpack (slot #*"), "large backpack (slot #3)"));
    }

    @Test
    void packDataMustSpecifyASafeBackgroundAndCanOnlyTargetStainedPanes() {
        assertThrows(IllegalArgumentException.class, () -> new Rules(7, PANES, Map.of(), Map.of(), null));
        assertThrows(IllegalArgumentException.class, () -> new Rules(0, PANES, Map.of(), Map.of(), null));
        assertThrows(IllegalArgumentException.class, () -> new Rules(4, Set.of(), Map.of(), Map.of(), null));
        assertThrows(IllegalArgumentException.class, () -> new Rules(4, Set.of("minecraft:paper"), Map.of(), Map.of(), null));
        assertThrows(IllegalArgumentException.class, () -> new Rules(4, PANES, Map.of(), Map.of("Test", 7), null));
        assertThrows(IllegalArgumentException.class, () -> new Automatic(List.of(), List.of(), List.of(), List.of(),
                Map.of("*", Set.of("minecraft:paper"))));
    }
}
