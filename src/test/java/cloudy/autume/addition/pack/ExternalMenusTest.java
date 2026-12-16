package cloudy.autume.addition.pack;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

final class ExternalMenusTest {
    private static final ExternalMenus.Rules RULES = new ExternalMenus.Rules(4,
            Set.of("minecraft:black_stained_glass_pane"), Map.of("minecraft:barrier", "Close"),
            Map.of("SkyBlock Menu", 6, "Bank", 4));

    @Test
    void onlyMatchingDisplayMenusCanHideTrueEmptySlots() {
        long fillers = 1L << 53 | 1L << 5;
        long empty = 1L << 8;
        assertEquals(fillers | empty, RULES.mask("SkyBlock Menu", 6, true, fillers, empty));
        assertEquals(3L, RULES.mask(ExternalMenus.plain("§6Bank\u00a0"), 4, true, 1, 2));
        assertEquals(0, RULES.mask("Bank", 5, false, 1, 2));
        assertEquals(0, RULES.mask("Bank Account", 4, false, 1, 2));
        assertEquals("", ExternalMenus.plain("§8 \u200b\u00a0"));
    }

    @Test
    void aMatchingTitleAndSizeWithoutNavigationKeepEveryFrame() {
        assertEquals(0, RULES.mask("SkyBlock Menu", 6, false, 0, (1L << 54) - 1));
        assertEquals(0, RULES.mask("SkyBlock Menu", 6, false, 1L << 14, 1L << 53));
        assertEquals(0, RULES.mask("Bank", 4, false, 1, 2));
    }

    @Test
    void inputSlotsAndUnrelatedContainersStayVisible() {
        assertEquals(1, RULES.mask("Reforge Item", 6, true, 1, 2));
        assertEquals(0, RULES.mask("Chest", 3, false, 1, 2));
        assertEquals(0, RULES.mask("Unrelated Container", 6, false, 1, 2));
        assertEquals(0, RULES.mask("Reward Shop", 3, true, 0, 2));
    }

    @Test
    void terminalsRemainUntouchedEvenWithNavigationEvidence() {
        var titles = List.of("Click in order!", "What starts with: 'A'?", "Correct all the panes!",
                "Change all to same color!", "Click the button on time!", "Select all the RED items!");
        int[] rows = {4, 5, 5, 5, 6, 6};
        for (int i = 0; i < rows.length; i++) assertEquals(0, RULES.mask(titles.get(i), rows[i], true, 1, 2));
    }

    @Test
    void packDataMustSpecifyASafeBackgroundAndCanOnlyTargetStainedPanes() {
        var gson = new Gson();
        assertEquals(RULES, gson.fromJson(gson.toJson(RULES), ExternalMenus.Rules.class));
        assertThrows(IllegalArgumentException.class, () -> new ExternalMenus.Rules(7, RULES.fillerPanes(), Map.of(), Map.of()));
        assertThrows(IllegalArgumentException.class, () -> new ExternalMenus.Rules(4, Set.of("minecraft:paper"), Map.of(), Map.of()));
        assertThrows(IllegalArgumentException.class, () -> new ExternalMenus.Rules(4, RULES.fillerPanes(), Map.of(), Map.of("Test", 7)));
    }
}
