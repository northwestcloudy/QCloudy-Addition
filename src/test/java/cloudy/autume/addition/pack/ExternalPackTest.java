package cloudy.autume.addition.pack;

import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

final class ExternalPackTest {
    @Test
    void onlyDirectResourcePackChildrenAndTheExactExtensionAreEligible(@TempDir Path dir) throws IOException {
        for (var name : List.of("Wallie.qca", "My Pack.QCA", "材质包.qca")) assertTrue(ExternalPack.hasSuffix(name));
        for (var name : List.of(".qca", "a.zip", "a.qca.zip", "a.qca.disabled", "notes.qca1")) assertFalse(ExternalPack.hasSuffix(name));
        Path root = Files.createDirectory(dir.resolve("resourcepacks"));
        var file = Files.createFile(root.resolve("Wallie.qca"));
        assertTrue(ExternalPack.inPackDirectory(file, root));
        assertFalse(ExternalPack.inPackDirectory(root.resolve("../datapacks/x.qca"), root));
        assertFalse(ExternalPack.inPackDirectory(root.resolve("sub/x.qca"), root));
        assertFalse(ExternalPack.inPackDirectory(file, null));
        if (System.getProperty("os.name").contains("Mac")) {
            assertFalse(ExternalPack.inPackDirectory(Files.createSymbolicLink(root.resolve("link.qca"), file), root));
        }
    }

    private static final Identifier SWORD = Identifier.parse("qcloudy_addition:overrides/minecraft/diamond_sword");
    private static final Identifier PAPER = Identifier.parse("minecraft:paper");
    private static final Identifier ROD = Identifier.parse("minecraft:blaze_rod");
    private static final Identifier CUSTOM = Identifier.parse("other:menu");
    private static final ExternalItemModels.Rules RULES = new ExternalItemModels.Rules(
            Map.of("paper", SWORD, "diamond_sword", SWORD),
            Map.of("ATOMSPLIT_KATANA", SWORD, "VOIDWALKER_KATANA", SWORD, "VOIDEDGE_KATANA", SWORD, "VORPAL_KATANA", SWORD));

    @Test
    void paperAlwaysKeepsTheIncomingModelEvenWithASpecialId() {
        for (var key : List.of(PAPER, CUSTOM, ROD)) {
            for (var id : List.of("", "ATOMSPLIT_KATANA", "MENU")) assertSame(key, RULES.resolve(key, "paper", id));
        }
    }

    @Test
    void aKatanaRequiresAnExactSkyBlockId() {
        for (var id : RULES.skyBlock().keySet()) assertEquals(SWORD, RULES.resolve(ROD, "blaze_rod", id));
        for (var id : List.of("", "KATANA", "VOIDEDGE_KATANA_FAKE", "BLAZE_ROD", "Atomsplit Katana")) {
            assertSame(ROD, RULES.resolve(ROD, "blaze_rod", id));
        }
        assertSame(CUSTOM, RULES.resolve(CUSTOM, "diamond_sword", ""));
        assertEquals(SWORD, RULES.resolve(Identifier.withDefaultNamespace("diamond_sword"), "diamond_sword", ""));
        assertEquals(ROD, new ExternalItemModels.Rules(Map.of(), Map.of()).resolve(ROD, "blaze_rod", "VORPAL_KATANA"));
    }

    @Test
    void skyFadesAcrossMidnightAndResetsAtDawn() {
        var sky = new ExternalSky.Entry("night", 1080, 1140, 265, 325, true, -1).layer();
        assertEquals(0, sky.opacity(6000));
        assertEquals(.5f, sky.opacity(12500), .001f);
        assertEquals(1, sky.opacity(18000));
        assertEquals(1, sky.opacity(42000));
        assertEquals(0, sky.opacity(0));
        assertEquals(0, sky.opacity(-24000));
    }

    @Test
    void invalidSkyDefinitionsCannotLoadOutsideTheSkyDirectory() {
        for (var file : List.of("../escape", "x/y", "other:sky", "")) {
            assertThrows(IllegalArgumentException.class, () -> new ExternalSky.Entry(file, 0, 1, 2, 3, false, 1).layer());
        }
        assertThrows(IllegalArgumentException.class, () -> new ExternalSky.Entry("a", 0, 100, 1, 2, false, 1).layer());
        assertThrows(IllegalArgumentException.class, () -> new ExternalSky.Entry("a", 0, 0, 100, 200, false, 1).layer());
    }
}
