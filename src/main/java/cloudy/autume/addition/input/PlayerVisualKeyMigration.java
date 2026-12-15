package cloudy.autume.addition.input;

import cloudy.autume.addition.QCloudyAdditionClient.ChordAction;
import cloudy.autume.addition.compat.MinecraftInputCompat;
import cloudy.autume.addition.config.ModConfig;
import com.mojang.blaze3d.platform.InputConstants;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/** A null key leaves that binding unchanged. An absent plan means migration has already run. */
public record PlayerVisualKeyMigration(InputConstants.Key open, InputConstants.Key empty) {
    public static Optional<PlayerVisualKeyMigration> plan(ModConfig.Keybinds bindings, String oldOpen, String oldEmpty,
                                                          Function<ChordAction, String> current) {
        if (bindings.playerVisualKeysImported) return Optional.empty();
        Set<String> occupied = new HashSet<>();
        for (ChordAction action : ChordAction.values()) occupied.add(current.apply(action));
        var open = candidate(oldOpen, current.apply(ChordAction.OPEN_APPEARANCE), bindings.openAppearanceModifiers, occupied);
        var empty = candidate(oldEmpty, current.apply(ChordAction.TOGGLE_EMPTY_HAND), bindings.toggleEmptyHandModifiers, occupied);
        return Optional.of(new PlayerVisualKeyMigration(open, empty));
    }

    private static InputConstants.Key candidate(String name, String current, int modifiers, Set<String> occupied) {
        if (name == null || !InputConstants.UNKNOWN.getName().equals(current) || modifiers != 0) return null;
        if (!name.startsWith("key.keyboard.") && !name.startsWith("key.mouse.") && !name.startsWith("scancode.")) return null;
        InputConstants.Key input;
        try {
            input = InputConstants.getKey(name);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
        // SDL queries its 512-entry keyboard state by index when the window regains focus.
        if (input.equals(InputConstants.UNKNOWN) || input.getValue() < 0
                || (input.getType() == MinecraftInputCompat.KEYBOARD && input.getValue() >= 512)
                || (input.getType() == InputConstants.Type.MOUSE && !HotkeyInputs.supportedMouseButton(input.getValue()))) return null;
        return occupied.add(input.getName()) ? input : null;
    }
}
