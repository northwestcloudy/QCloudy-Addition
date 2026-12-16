package cloudy.autume.addition.pack;

import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

final class ExternalPackTest {
    @Test
    void onlyDirectResourcePackChildrenAndTheExactExtensionAreEligible(@TempDir Path dir) throws IOException {
        for (var name : List.of("Wallie.qca", "My Pack.QCA", "材质包.qca", "a.qca.zip", "file/ICE.QCA.ZIP"))
            assertTrue(ExternalPack.hasSuffix(name));
        for (var name : List.of(".qca", ".qca.zip", "file/.qca.zip", "a.zip", "a.qca.zip.zip", "a.qca.disabled", "notes.qca1"))
            assertFalse(ExternalPack.hasSuffix(name));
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

    @Test
    void onlyLocalDoubleExtensionPacksMountTheAdditionalLayer(@TempDir Path root) throws IOException {
        List<String> original = List.of("overlay_1");
        var zip = Files.createFile(root.resolve("Test.qca.zip"));
        assertEquals(List.of("overlay_1", "qca"), ExternalPack.overlays(zip, root, original));
        assertEquals(List.of("overlay_1"), original);
        assertEquals(List.of("qca"), ExternalPack.overlays(zip, root, List.of("qca")));
        for (String file : List.of("Other.zip", "Old.qca", "sub/Test.qca.zip", "Test.qca.zip.bak")) {
            assertSame(original, ExternalPack.overlays(root.resolve(file), root, original));
        }
        assertSame(original, ExternalPack.overlays(zip, null, original));
        if (System.getProperty("os.name").contains("Mac")) {
            var link = Files.createSymbolicLink(root.resolve("Link.qca.zip"), zip);
            assertSame(original, ExternalPack.overlays(link, root, original));
        }
    }

    private static final Identifier SWORD = Identifier.parse("qcloudy_addition:overrides/minecraft/diamond_sword");
    private static final Identifier STONE = Identifier.parse("qcloudy_addition:overrides/minecraft/stone_sword");
    private static final Identifier PAPER = Identifier.parse("minecraft:paper");
    private static final Identifier ROD = Identifier.parse("minecraft:blaze_rod");
    private static final Identifier CUSTOM = Identifier.parse("hypixel_skyblock:item/example");
    private static final Identifier DIAMOND_SWORD = Identifier.parse("minecraft:diamond_sword");
    private static final Identifier STONE_SWORD = Identifier.parse("minecraft:stone_sword");
    private static final ExternalItemModels.Rules RULES = new ExternalItemModels.Rules(
            Map.of("paper", SWORD, "arrow", SWORD, "diamond_sword", SWORD, "stone_sword", STONE),
            Map.of("ATOMSPLIT_KATANA", SWORD, "VOIDWALKER_KATANA", SWORD, "VOIDEDGE_KATANA", SWORD, "VORPAL_KATANA", SWORD));

    @Test
    void paperAndArrowsRetainIncomingModelsBeforeAnySpecialMapping() {
        for (var item : List.of(PAPER, Identifier.parse("minecraft:arrow"), Identifier.parse("minecraft:spectral_arrow"),
                Identifier.parse("minecraft:tipped_arrow"))) {
            for (var key : List.of(item, CUSTOM, DIAMOND_SWORD)) {
                for (var id : List.of("", "ATOMSPLIT_KATANA", "MENU")) assertSame(key, RULES.resolve(key, item, id));
            }
            assertNull(RULES.resolve(null, item, "ATOMSPLIT_KATANA"));
        }
    }

    @Test
    void realGearStillUsesTheMappedMaterialButUnmappedItemsKeepTheirModels() {
        for (var key : List.of(STONE_SWORD, DIAMOND_SWORD, CUSTOM, PAPER)) {
            assertEquals(STONE, RULES.resolve(key, STONE_SWORD, "DARK_CLAYMORE"));
            assertEquals(SWORD, RULES.resolve(key, DIAMOND_SWORD, "DARK_CLAYMORE"));
            assertEquals(key.equals(STONE_SWORD) ? STONE : key, RULES.resolve(key, STONE_SWORD, ""));
            assertSame(key, RULES.resolve(key, ROD, "UNLISTED"));
        }
        assertNull(RULES.resolve(null, STONE_SWORD, ""));
        assertNull(RULES.resolve(null, ROD, "ATOMSPLIT_KATANA"));
        assertSame(CUSTOM, RULES.resolve(CUSTOM, ROD, ""));
        assertSame(ROD, RULES.resolve(ROD, ROD, ""));
    }

    @Test
    void distinctModelsOnVisualEntitiesAndParticlesAreNotOrdinaryGear() {
        for (Identifier model : List.of(CUSTOM, Identifier.parse("minecraft:poppy"))) {
            assertSame(model, RULES.resolve(model, STONE_SWORD, "", false, false));
            assertSame(model, RULES.resolve(model, STONE_SWORD, "DARK_CLAYMORE", true, false));
            assertEquals(STONE, RULES.resolve(model, STONE_SWORD, "DARK_CLAYMORE", false, false));
            assertEquals(SWORD, RULES.resolve(model, ROD, "ATOMSPLIT_KATANA", true, false));
        }
        assertEquals(STONE, RULES.resolve(STONE_SWORD, STONE_SWORD, "", true, false));
        var other = Identifier.parse("example:item/cosmetic/flower");
        assertSame(other, RULES.resolve(other, STONE_SWORD, "OTHER"));
    }

    @Test
    void iconsAndProfileHeadsStayDistinctEvenWhenThePackDefinesTheirCarrier() {
        for (String name : List.of("player_head", "armor_stand", "filled_map", "map", "carrot_on_a_stick",
                "book", "polar_bear_spawn_egg", "music_disc_blocks", "barrier", "item_frame")) {
            var pack = new ExternalItemModels.Rules(Map.of(name, SWORD), Map.of("CUSTOM", STONE));
            var carrier = Identifier.withDefaultNamespace(name);
            assertSame(CUSTOM, pack.resolve(CUSTOM, carrier, "ITEM"));
            assertEquals(SWORD, pack.resolve(carrier, carrier, "ITEM"));
            assertEquals(STONE, pack.resolve(CUSTOM, carrier, "CUSTOM"));
        }
        var head = Identifier.parse("minecraft:player_head");
        var pack = new ExternalItemModels.Rules(Map.of("player_head", STONE), Map.of());
        assertSame(head, pack.resolve(head, head, "PET", false, true));
        assertEquals(STONE, pack.resolve(head, head, "HEAD", false, false));
    }

    @Test
    void baseModelsCannotDiscardFunctionalStatesOrShadowAnExactRule() {
        var states = Set.of("selected", "cooldown");
        var partial = new ExternalItemModels.Rules(RULES.base(), RULES.skyBlock(),
                Map.of(CUSTOM, states, STONE, Set.of("using_item", "use_duration"), SWORD, states));
        assertSame(CUSTOM, partial.resolve(CUSTOM, STONE_SWORD, "TEST"));
        assertEquals(SWORD, partial.resolve(CUSTOM, DIAMOND_SWORD, "TEST"));
        assertEquals(SWORD, partial.resolve(CUSTOM, STONE_SWORD, "ATOMSPLIT_KATANA"));
        assertEquals(STONE, RULES.resolve(CUSTOM, STONE_SWORD, "TEST"));
    }

    @Test
    void aKatanaRequiresAnExactSkyBlockId() {
        for (var id : RULES.skyBlock().keySet()) {
            assertEquals(SWORD, RULES.resolve(ROD, ROD, id));
            assertEquals(SWORD, RULES.resolve(CUSTOM, STONE_SWORD, id));
        }
        for (var id : List.of("", "KATANA", "VOIDEDGE_KATANA_FAKE", "BLAZE_ROD", "Atomsplit Katana")) {
            assertSame(CUSTOM, RULES.resolve(CUSTOM, ROD, id));
            assertSame(ROD, RULES.resolve(ROD, ROD, id));
        }
    }

    @Test
    void drillToolsAndArrowAmmoAreProtectedIndependentlyOfTheirBaseItem() {
        for (var id : List.of("MITHRIL_DRILL_1", "MITHRIL_DRILL_2", "GEMSTONE_DRILL_1", "GEMSTONE_DRILL_2",
                "GEMSTONE_DRILL_3", "GEMSTONE_DRILL_4", "TITANIUM_DRILL_1", "TITANIUM_DRILL_2", "TITANIUM_DRILL_3",
                "TITANIUM_DRILL_4", "DIVAN_DRILL", "NEW_DRILL_12", "ARROW", "BOUNCY_ARROW", "GOLD_TIPPED_ARROW")) {
            assertSame(CUSTOM, RULES.resolve(CUSTOM, STONE_SWORD, id), id);
            var explicit = new ExternalItemModels.Rules(RULES.base(), Map.of(id, SWORD));
            assertSame(CUSTOM, explicit.resolve(CUSTOM, DIAMOND_SWORD, id), id);
        }
        for (var id : List.of("TITANIUM_DRILL_ENGINE", "DRILL_FUEL", "DRILL_PART", "ARROW_SWAPPER",
                "TOXIC_ARROW_POISON", "MITHRIL_DRILL_1_FAKE")) {
            assertEquals(STONE, RULES.resolve(CUSTOM, STONE_SWORD, id), id);
        }
    }

    @Test
    void cosmeticModelsSurviveBothFallbackAndExplicitMappingsWithoutNeedingARuneId() {
        var leather = Identifier.parse("minecraft:leather_boots");
        var diamond = Identifier.parse("minecraft:diamond_boots");
        var pack = new ExternalItemModels.Rules(Map.of("diamond_boots", SWORD), Map.of("BOOTS", STONE));
        for (String effect : List.of("taylor/fall26/flower_petal_3_tintable", "taylor/fall26/flower_leaf_maple_aut",
                "taylor/fall26/candy_choc_cube", "bundles/halloween26/pumpkin_1_tintable",
                "bundles/blackfriday26/elven_flame", "future/another_effect")) {
            var model = Identifier.parse("hypixel_skyblock:item/cosmetic/" + effect);
            for (Identifier item : List.of(leather, diamond, ROD, STONE_SWORD)) {
                for (String id : List.of("", "LEATHER_BOOTS", "BOOTS", "RUNE", "UNIQUE_RUNE"))
                    assertSame(model, pack.resolve(model, item, id), effect);
            }
        }
    }

    @Test
    void standaloneRunesKeepTheirIconsEvenIfAPackOverridesPlayerHeads() {
        var head = Identifier.parse("minecraft:player_head");
        var pack = new ExternalItemModels.Rules(Map.of("player_head", STONE), Map.of("RUNE", SWORD, "UNIQUE_RUNE", SWORD));
        for (String id : List.of("RUNE", "UNIQUE_RUNE")) {
            assertSame(head, pack.resolve(head, head, id));
            assertSame(CUSTOM, pack.resolve(CUSTOM, head, id));
            assertNull(pack.resolve(null, head, id));
        }
        for (String id : List.of("", "RUNE_PEDESTAL", "RUNIC_BOOTS", "UNIQUE_RUNE_FRAGMENT"))
            assertEquals(STONE, pack.resolve(head, head, id));
    }

    @Test
    void ordinaryGearAndLookalikePathsStillMatchThePack() {
        var boots = Identifier.parse("minecraft:diamond_boots");
        var texture = Identifier.parse("qcloudy_addition:overrides/minecraft/diamond_boots");
        var pack = new ExternalItemModels.Rules(Map.of("diamond_boots", texture), RULES.skyBlock());
        for (String key : List.of("minecraft:diamond_boots", "hypixel_skyblock:item/uncategorized/dark_claymore",
                "hypixel_skyblock:item/cosmetic_armor/test",
                "hypixel_skyblock:item/decoration/statue/snake")) {
            var model = Identifier.parse(key);
            assertEquals(texture, pack.resolve(model, boots, "NECRON_BOOTS"));
            assertEquals(SWORD, pack.resolve(model, ROD, "ATOMSPLIT_KATANA"));
        }
    }

    @Test
    void disablingOrUsingASpecialOnlyPackLeavesOrdinaryStacksAlone() {
        for (var specials : List.of(Map.<String, Identifier>of(), RULES.skyBlock())) {
            var rules = new ExternalItemModels.Rules(Map.of(), specials);
            assertSame(CUSTOM, rules.resolve(CUSTOM, STONE_SWORD, "DARK_CLAYMORE"));
        }
        assertSame(CUSTOM, new ExternalItemModels.Rules(Map.of(), Map.of()).resolve(CUSTOM, ROD, "ATOMSPLIT_KATANA"));
        assertSame(CUSTOM, RULES.resolve(CUSTOM, Identifier.parse("another_mod:stone_sword"), "ATOMSPLIT_KATANA"));
        var shard = Identifier.parse("qcloudy_addition:shards/guide");
        assertSame(shard, RULES.resolve(shard, Identifier.parse("minecraft:player_head"), ""));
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
