package cloudy.autume.addition.config;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

final class PlayerVisualMigrationTest {
    private static final String EXAMPLE = """
            {
              "configVersion":4, "enabled":false, "scaleOwnPlayer":false, "scaleOtherPlayers":true,
              "scaleHeldItems":false, "scaleArmor":true, "headScale":0.79, "bodyScale":0.38,
              "viewModelEnabled":false, "compactEmptyHands":false, "hideEmptyHands":true,
              "twoHandedMaps":false, "emptyHandScale":0.67,
              "mainHandScale":0.65, "mainPositionX":-0.19, "mainPositionY":0.17, "mainPositionZ":-0.09,
              "mainRotationX":13, "mainRotationY":-18, "mainRotationZ":24,
              "offHandScale":0.88, "offPositionX":0.23, "offPositionY":-0.31, "offPositionZ":0.34,
              "offRotationX":-11, "offRotationY":16, "offRotationZ":-22
            }
            """;

    private static JsonObject example() {
        return JsonParser.parseString(EXAMPLE).getAsJsonObject();
    }

    @Test
    void readsAllFieldsIncludingDisabledFeaturesAndLeavesOriginalIntact(@TempDir Path dir) throws IOException {
        Path file = Files.writeString(dir.resolve("dynamic_player_model.json"), EXAMPLE);
        var v = PlayerVisualMigration.read(file);
        assertFalse(v.modelEnabled);
        assertFalse(v.ownPlayer);
        assertTrue(v.otherPlayers);
        assertFalse(v.scaleHeldItems);
        assertTrue(v.scaleArmor);
        assertEquals(79, v.headPercent);
        assertEquals(38, v.bodyPercent);
        assertFalse(v.viewEnabled);
        assertFalse(v.compactEmptyHand);
        assertTrue(v.hideEmptyHand);
        assertFalse(v.twoHandedMaps);
        assertEquals(67, v.emptyHandPercent);
        assertArrayEquals(new int[]{65, -19, 17, -9, 13, -18, 24}, hand(v.main));
        assertArrayEquals(new int[]{88, 23, -31, 34, -11, 16, -22}, hand(v.off));
        assertEquals(EXAMPLE, Files.readString(file));
    }

    private static int[] hand(PlayerVisualSettings.Hand value) {
        return new int[]{value.scalePercent, value.x, value.y, value.z, value.pitch, value.yaw, value.roll};
    }

    @Test
    void followsEarlierAppearanceFormatsAndBounds() {
        var object = example();
        object.addProperty("configVersion", 1);
        var first = PlayerVisualMigration.decode(object);
        assertTrue(first.viewEnabled && first.compactEmptyHand && first.twoHandedMaps);
        assertEquals(82, first.emptyHandPercent);
        assertEquals(100, first.off.scalePercent);
        assertFalse(first.scaleArmor);
        object.addProperty("configVersion", 2);
        var second = PlayerVisualMigration.decode(object);
        assertTrue(second.twoHandedMaps);
        assertFalse(second.scaleArmor || second.viewEnabled);
        assertEquals(-22, second.off.roll);
        object.addProperty("configVersion", 3);
        object.addProperty("mainPositionY", 8);
        object.addProperty("offRotationZ", -360);
        object.addProperty("bodyScale", 0);
        var third = PlayerVisualMigration.decode(object);
        assertTrue(third.scaleArmor && third.twoHandedMaps);
        assertEquals(50, third.main.y);
        assertEquals(-45, third.off.roll);
        assertEquals(5, third.bodyPercent);
    }

    @Test
    void rejectsCorruptAndUnrecognizedFilesWithoutWriting(@TempDir Path dir) throws IOException {
        for (var text : new String[]{"{", "null", "{}", "{\"enabled\":1}", "{\"bodyScale\":\"bad\"}",
                "{\"enabled\":true,\"configVersion\":5}", "{\"enabled\":true,\"bodyScale\":1e200}"}) {
            Path file = Files.writeString(dir.resolve("dynamic_player_model.json"), text);
            assertThrows(RuntimeException.class, () -> PlayerVisualMigration.read(file));
            assertEquals(text, Files.readString(file));
        }
    }

    @Test
    void sameSourcePreservesLaterQcaEditsAcrossReloadButChangedSourceIsImported() {
        var config = new ModConfig();
        config.hudStyle.showOwnNameTag = true;
        config.chat.middleClickLd = true;
        assertTrue(PlayerVisualMigration.sync(config, PlayerVisualMigration.decode(example()), () -> true));
        assertEquals(64, config.playerVisualSourceHash.length());
        config.playerVisuals.main.pitch = 42;
        var gson = new Gson();
        var restored = gson.fromJson(gson.toJson(config), ModConfig.class);
        restored.normalize();
        assertTrue(PlayerVisualMigration.sync(restored, PlayerVisualMigration.decode(example()), () -> fail("unexpected save")));
        assertEquals(42, restored.playerVisuals.main.pitch);
        assertTrue(restored.hudStyle.showOwnNameTag && restored.chat.middleClickLd);
        var changed = example();
        changed.addProperty("mainRotationX", -6);
        assertTrue(PlayerVisualMigration.sync(restored, PlayerVisualMigration.decode(changed), () -> true));
        assertEquals(-6, restored.playerVisuals.main.pitch);
    }

    @Test
    void failedSaveDoesNotMarkMigrationComplete() {
        var config = new ModConfig();
        var original = config.playerVisuals;
        config.playerVisualSourceHash = "older";
        var snapshot = PlayerVisualMigration.decode(example());
        assertFalse(PlayerVisualMigration.sync(config, snapshot, () -> false));
        assertSame(original, config.playerVisuals);
        assertEquals("older", config.playerVisualSourceHash);
        assertThrows(IllegalStateException.class, () -> PlayerVisualMigration.sync(config, snapshot,
                () -> { throw new IllegalStateException(); }));
        assertSame(original, config.playerVisuals);
        assertEquals("older", config.playerVisualSourceHash);
    }

    @Test
    void presetsAndPageResetsKeepMasterSwitchesAndTheOtherPage() {
        var v = PlayerVisualMigration.decode(example());
        v.modelEnabled = v.viewEnabled = true;
        v.apply(PlayerVisualSettings.Preset.CHIBI);
        assertEquals(100, v.headPercent);
        assertEquals(35, v.bodyPercent);
        assertTrue(v.otherPlayers && v.scaleArmor && v.hideEmptyHand);
        v.apply(PlayerVisualSettings.Preset.SMALL);
        assertEquals(65, v.headPercent);
        assertEquals(65, v.bodyPercent);
        v.resetProportions();
        assertFalse(v.otherPlayers || v.scaleArmor);
        assertEquals(45, v.bodyPercent);
        assertEquals(-22, v.off.roll);
        assertFalse(PlayerVisualOptions.available("compact_empty", v));
        assertFalse(PlayerVisualOptions.available("empty_scale", v));
        v.apply(PlayerVisualSettings.Preset.CHIBI);
        v.resetFirstPerson();
        assertEquals(35, v.bodyPercent);
        assertTrue(v.modelEnabled && v.viewEnabled && v.twoHandedMaps);
        assertTrue(PlayerVisualOptions.available("empty_scale", v));
        assertArrayEquals(hand(new PlayerVisualSettings.Hand()), hand(v.main));
        assertArrayEquals(hand(new PlayerVisualSettings.Hand()), hand(v.off));
    }
}
