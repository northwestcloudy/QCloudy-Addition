package cloudy.autume.addition.input;

import cloudy.autume.addition.QCloudyAdditionClient.ChordAction;
import cloudy.autume.addition.config.ModConfig;
import com.google.gson.Gson;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Options;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

final class PlayerVisualKeyMigrationTest {
    private static final String OPEN = "key.keyboard.f8";
    private static final String EMPTY = "key.mouse.middle";
    private final ModConfig config = new ModConfig();
    private final EnumMap<ChordAction, String> current = new EnumMap<>(ChordAction.class);

    PlayerVisualKeyMigrationTest() {
        for (ChordAction action : ChordAction.values()) current.put(action, InputConstants.UNKNOWN.getName());
        current.put(ChordAction.OPEN_CONFIG, "key.keyboard.o");
    }

    @Test
    void importsSeparateKeyboardAndMouseBindingsWithoutRepurposingO() {
        var plan = plan(OPEN, EMPTY);
        assertEquals(OPEN, plan.open().getName());
        assertEquals(EMPTY, plan.empty().getName());
        assertEquals("key.keyboard.o", current.get(ChordAction.OPEN_CONFIG));
        assertNull(plan("key.keyboard.o", EMPTY).open());
        assertNull(plan(OPEN, "key.keyboard.o").empty());
    }

    @Test
    void existingKeysAndChordModifiersTakePriorityIndependently() {
        current.put(ChordAction.OPEN_APPEARANCE, "key.keyboard.j");
        var plan = plan(OPEN, EMPTY);
        assertNull(plan.open());
        assertEquals(EMPTY, plan.empty().getName());
        current.put(ChordAction.TOGGLE_EMPTY_HAND, "key.mouse.5");
        assertNull(plan(OPEN, EMPTY).empty());
        current.put(ChordAction.OPEN_APPEARANCE, InputConstants.UNKNOWN.getName());
        assertNull(plan("key.mouse.5", EMPTY).open());
        config.keybinds.openAppearanceModifiers = 2;
        assertNull(plan(OPEN, EMPTY).open());
        current.put(ChordAction.TOGGLE_EMPTY_HAND, InputConstants.UNKNOWN.getName());
        config.keybinds.toggleEmptyHandModifiers = 4;
        assertNull(plan(OPEN, EMPTY).empty());
    }

    @Test
    void neverStealsChatOrShardKeysOrAssignsOneKeyTwice() {
        var duplicate = plan(OPEN, OPEN);
        assertEquals(OPEN, duplicate.open().getName());
        assertNull(duplicate.empty());
        current.put(ChordAction.OPEN_SHARD_FUSION, OPEN);
        current.put(ChordAction.PEEK_CHAT, EMPTY);
        var occupied = plan(OPEN, EMPTY);
        assertNull(occupied.open());
        assertNull(occupied.empty());
    }

    @Test
    void badOrMissingSourceKeyDoesNotBlockTheOtherKey() {
        assertNull(plan(null, null).open());
        assertNull(plan(null, null).empty());
        for (String invalid : List.of("", "invalid", "key.keyboard.unknown", "key.keyboard.invalid",
                "key.keyboard.512", "key.keyboard.-5", "key.mouse.999")) {
            var plan = plan(invalid, EMPTY);
            assertNull(plan.open(), invalid);
            assertEquals(EMPTY, plan.empty().getName(), invalid);
        }
    }

    @Test
    void savedModifiersSurviveAndClearingEitherKeyCannotReactivateImport() {
        assertFalse(config.keybinds.playerVisualKeysImported);
        config.keybinds.openAppearanceModifiers = 0x12;
        config.keybinds.toggleEmptyHandModifiers = 0x29;
        config.keybinds.playerVisualKeysImported = true;
        var gson = new Gson();
        var restored = gson.fromJson(gson.toJson(config), ModConfig.class);
        restored.normalize();
        assertEquals(2, restored.keybinds.openAppearanceModifiers);
        assertEquals(9, restored.keybinds.toggleEmptyHandModifiers);
        restored.keybinds.openAppearanceModifiers = 0;
        restored.keybinds.toggleEmptyHandModifiers = 0;
        assertTrue(PlayerVisualKeyMigration.plan(restored.keybinds, OPEN, EMPTY, current::get).isEmpty());
    }

    @Test
    void bothLoadAndSaveHooksAreInstalledOnVanillaOptions() {
        var names = Arrays.stream(Options.class.getDeclaredMethods()).map(method -> method.getName()).toList();
        assertTrue(names.stream().anyMatch(name -> name.contains("qca$importAppearanceKeys")));
        assertTrue(names.stream().anyMatch(name -> name.contains("qca$preserveAppearanceKeys")));
    }

    private PlayerVisualKeyMigration plan(String open, String empty) {
        return PlayerVisualKeyMigration.plan(config.keybinds, open, empty, current::get).orElseThrow();
    }
}
