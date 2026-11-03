package cloudy.autume.addition.dungeon;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Verifies the real client target is transformed by Fabric's unit-test launcher. */
final class TerminalMiddleClickMixinTest {
    @Test
    void installsThePhysicalMouseConversionOnTheActualContainerScreen() {
        assertTrue(hasInjectedMethod("qca$convertTerminalLeftClick"));
    }

    @Test
    void retainsTheExistingGroupBuilderClickObserver() {
        assertTrue(hasInjectedMethod("qca$captureGroupBuilderFloor"));
    }

    private static boolean hasInjectedMethod(String name) {
        return Arrays.stream(AbstractContainerScreen.class.getDeclaredMethods())
                .anyMatch(method -> method.getName().contains(name));
    }
}
