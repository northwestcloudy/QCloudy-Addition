package cloudy.autume.addition.chat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

final class CaveWarpShortcutTest {
    @Test
    void bothAliasesResolveToTheSameDestinationOnce() {
        for (String alias : new String[]{"cave", "warp cave", "CAVE", "Warp Cave"}) {
            String result = CaveWarpShortcut.rewrite(alias);
            assertEquals("warp restless_cave", result);
            assertSame(result, CaveWarpShortcut.rewrite(result));
        }
    }

    @Test
    void leavesOtherWarpsArgumentsAndEmbeddedTextUntouched() {
        for (String command : new String[]{"", "warp", "warp hub", "warp torrhus", "warp caves",
                "warp cave extra", "cave extra", "cave_1", "party warp", "th", "helia", "ld",
                "msg Alex /warp cave", "pc /cave", "/cave", "/warp cave"}) {
            assertSame(command, CaveWarpShortcut.rewrite(command), command);
        }
    }
}
