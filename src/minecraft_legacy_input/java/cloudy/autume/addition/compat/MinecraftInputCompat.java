package cloudy.autume.addition.compat;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;

/** Maps the platform inputs to the modifier bits persisted in QCA configuration. */
public final class MinecraftInputCompat {
    public static final int MOD_SHIFT = 1;
    public static final int MOD_CONTROL = 2;
    public static final int MOD_ALT = 4;
    public static final int MOD_SUPER = 8;
    public static final int LAST_MOUSE_BUTTON = org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_LAST;
    public static final InputConstants.Type KEYBOARD = InputConstants.Type.KEYSYM;

    private MinecraftInputCompat() {
    }

    public static int canonicalModifiers(int flags) {
        return ((flags & InputConstants.MOD_SHIFT) != 0 ? MOD_SHIFT : 0)
                | ((flags & InputConstants.MOD_CONTROL) != 0 ? MOD_CONTROL : 0)
                | ((flags & InputConstants.MOD_ALT) != 0 ? MOD_ALT : 0)
                | ((flags & InputConstants.MOD_SUPER) != 0 ? MOD_SUPER : 0);
    }

    public static int activeModifiers(Window window) {
        return (eitherDown(window, InputConstants.KEY_LSHIFT, InputConstants.KEY_RSHIFT) ? MOD_SHIFT : 0)
                | (eitherDown(window, InputConstants.KEY_LCONTROL, InputConstants.KEY_RCONTROL) ? MOD_CONTROL : 0)
                | (eitherDown(window, InputConstants.KEY_LALT, InputConstants.KEY_RALT) ? MOD_ALT : 0)
                | (eitherDown(window, InputConstants.KEY_LSUPER, InputConstants.KEY_RSUPER) ? MOD_SUPER : 0);
    }

    private static boolean eitherDown(Window window, int left, int right) {
        return InputConstants.isKeyDown(window, left) || InputConstants.isKeyDown(window, right);
    }

    public static boolean isModifierKey(int key) {
        return switch (key) {
            case InputConstants.KEY_LSHIFT, InputConstants.KEY_RSHIFT,
                 InputConstants.KEY_LCONTROL, InputConstants.KEY_RCONTROL,
                 InputConstants.KEY_LALT, InputConstants.KEY_RALT,
                 InputConstants.KEY_LSUPER, InputConstants.KEY_RSUPER -> true;
            default -> false;
        };
    }

    public static void releaseMouse(Window window, double x, double y) {
        InputConstants.grabOrReleaseMouse(window, InputConstants.CURSOR_NORMAL, x, y);
    }
}
