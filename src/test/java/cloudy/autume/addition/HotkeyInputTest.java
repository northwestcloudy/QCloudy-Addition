package cloudy.autume.addition;

import cloudy.autume.addition.compat.MinecraftInputCompat;
import cloudy.autume.addition.input.HotkeyInputs;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.MouseHandler;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class HotkeyInputTest {
    @Test
    void acceptsStandardAndSideMouseButtons() {
        for (int button = InputConstants.MOUSE_BUTTON_LEFT; button <= InputConstants.MOUSE_BUTTON_5; button++) {
            assertTrue(HotkeyInputs.supportedMouseButton(button));
        }
        assertTrue(HotkeyInputs.supportedMouseButton((InputConstants.MOUSE_BUTTON_LEFT + 7)));
        assertFalse(HotkeyInputs.supportedMouseButton(-1));
        assertFalse(HotkeyInputs.supportedMouseButton(InputConstants.MOUSE_BUTTON_LEFT - 1));
        assertFalse(HotkeyInputs.supportedMouseButton(InputConstants.MOUSE_BUTTON_LEFT + 8));
    }

    @Test
    void nativeModifierEventsUseTheSameBitsAsExistingQcaConfigs() {
        assertEquals(1, MinecraftInputCompat.canonicalModifiers(InputConstants.MOD_SHIFT));
        assertEquals(2, MinecraftInputCompat.canonicalModifiers(InputConstants.MOD_CONTROL));
        assertEquals(4, MinecraftInputCompat.canonicalModifiers(InputConstants.MOD_ALT));
        assertEquals(8, MinecraftInputCompat.canonicalModifiers(InputConstants.MOD_SUPER));
        assertEquals(10, MinecraftInputCompat.canonicalModifiers(
                InputConstants.MOD_CONTROL | InputConstants.MOD_SUPER | InputConstants.MOD_CAPS_LOCK));
        assertEquals(0, MinecraftInputCompat.canonicalModifiers(InputConstants.MOD_NUM_LOCK));
    }

    @Test
    void installsKeyboardMouseAndCursorHandlersInTheRealClientClasses() {
        assertTrue(hasHook(KeyboardHandler.class, "aca$openConfigChord"));
        assertTrue(hasHook(MouseHandler.class, "aca$handleMouseChords"));
        assertTrue(hasHook(MouseHandler.class, "aca$captureCenteredCursor"));
        assertTrue(hasHook(MouseHandler.class, "aca$restoreCursor"));
        assertTrue(hasHook(MouseHandler.class, "aca$scrollPeekedChat"));
    }

    private static boolean hasHook(Class<?> type, String name) {
        return Arrays.stream(type.getDeclaredMethods()).anyMatch(method -> method.getName().contains(name));
    }
}
