package cloudy.autume.addition.input;

import cloudy.autume.addition.compat.MinecraftInputCompat;
import com.mojang.blaze3d.platform.InputConstants;

public final class HotkeyInputs {
    private HotkeyInputs() {
    }

    public static boolean supportedMouseButton(int button) {
        return button >= InputConstants.MOUSE_BUTTON_LEFT && button <= MinecraftInputCompat.LAST_MOUSE_BUTTON;
    }
}
