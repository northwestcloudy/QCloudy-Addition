package cloudy.autume.addition.config;

import cloudy.autume.addition.i18n.ModText;
import com.google.gson.Gson;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

final class WolfSlayerCardTest {
    private static final ConfigScreen.Feature FEATURE = ConfigScreen.Feature.WOLF_SLAYER_HELPER;
    private static final ConfigScreen.Feature TAGS = ConfigScreen.Feature.WOLF_SLAYER_HIDE_EXTRA_TAGS;
    private static final Gson GSON = new Gson();

    @Test
    void oneDefaultOffCardEnablesAndDisablesAllHighlightsAcrossReloads() {
        ModConfig config = new ModConfig();
        config.normalize();
        assertFalse(FEATURE.enabled(config));
        assertFalse(config.wolfSlayer.anyHighlight());
        assertFalse(FEATURE.hasSettings());
        assertNull(FEATURE.hudType());
        assertEquals(ConfigScreen.FeatureGroup.WOLF_SLAYER, FEATURE.group);
        for (boolean expected : List.of(true, false)) {
            FEATURE.toggle(config);
            config.normalize();
            config = GSON.fromJson(GSON.toJson(config), ModConfig.class);
            config.normalize();
            assertEquals(expected, FEATURE.enabled(config));
            assertEquals(expected, config.wolfSlayer.anyHighlight());
        }
    }

    @Test
    void nameTagsHaveAnIndependentDefaultOffSwitchWithNoHudOrSubmenu() {
        assertFalse(TAGS.hasSettings());
        assertNull(TAGS.hudType());
        assertEquals(FEATURE.group, TAGS.group);
        for (boolean enabled : List.of(false, true)) {
            ModConfig config = GSON.fromJson("{\"wolfSlayer\":{\"enabled\":" + enabled + "}}", ModConfig.class);
            config.normalize();
            assertFalse(TAGS.enabled(config));
            TAGS.toggle(config);
            config = GSON.fromJson(GSON.toJson(config), ModConfig.class);
            config.normalize();
            assertTrue(TAGS.enabled(config));
            assertEquals(enabled, config.wolfSlayer.anyHighlight());
            FEATURE.toggle(config);
            assertTrue(TAGS.enabled(config));
            TAGS.toggle(config);
            assertFalse(TAGS.enabled(config));
            assertEquals(!enabled, config.wolfSlayer.anyHighlight());
        }
    }

    @Test
    void eitherOldHighlightMigratesOnceButADisabledMasterAndHudOnlyDoNotEnableIt() {
        for (boolean boss : List.of(true, false)) {
            for (boolean p2 : List.of(true, false)) {
                String old = "\"bossHighlight\":" + boss + ",\"svenP2Solver\":" + p2;
                checkMigration(old, boss || p2);
                checkMigration("\"enabled\":true," + old, boss || p2);
                checkMigration("\"enabled\":false," + old, false);
            }
        }
        checkMigration("\"enabled\":true,\"spawnProgress\":true,\"bossStatus\":true", false);
        checkMigration("\"bossHighlight\":true", true);
        checkMigration("\"svenP2Solver\":true", true);
        checkMigration("", false);
    }

    private static void checkMigration(String fields, boolean expected) {
        ModConfig config = GSON.fromJson("{\"configVersion\":32,\"wolfSlayer\":{" + fields + "}}", ModConfig.class);
        config.normalize();
        assertEquals(33, config.configVersion);
        assertEquals(expected, FEATURE.enabled(config), fields);
        var stored = GSON.toJsonTree(config).getAsJsonObject();
        assertFalse(TAGS.enabled(config));
        assertEquals(Set.of("enabled", "hideExtraTags"), stored.getAsJsonObject("wolfSlayer").keySet());
        ModConfig restored = GSON.fromJson(stored, ModConfig.class);
        restored.normalize();
        assertEquals(expected, restored.wolfSlayer.anyHighlight(), fields);
        FEATURE.toggle(restored);
        restored.normalize();
        assertEquals(!expected, restored.wolfSlayer.anyHighlight(), fields);
    }

    @Test
    void slayerSidebarEntryIsPresentWithoutExternalModsAndNoWolfCardRemainsInCombat() {
        var features = UnifiedModIntegration.buildFeatures(List.of());
        var visible = ConfigScreen.visibleCategories(features.stream().map(f -> f.category).toList());
        assertTrue(visible.contains(ConfigScreen.Category.COMBAT));
        assertTrue(visible.contains(ConfigScreen.Category.SLAYER));
        var slayer = features.stream().filter(f -> f.category == ConfigScreen.Category.SLAYER)
                .map(f -> f.qcloudyFeature).toList();
        assertEquals(2, slayer.size());
        assertEquals(Set.of(FEATURE, TAGS), Set.copyOf(slayer));
        assertTrue(features.stream().noneMatch(f -> f.category == ConfigScreen.Category.COMBAT
                && f.qcloudyFeature.group == ConfigScreen.FeatureGroup.WOLF_SLAYER));
    }

    @Test
    void bothLanguagesExplainPredictionConfirmationAndServerRiskOnTheCard() {
        String previous = ConfigManager.get().language;
        try {
            for (String locale : List.of("en_us", "zh_cn")) {
                ConfigManager.get().language = locale;
                boolean english = locale.equals("en_us");
                var tags = UnifiedModIntegration.buildFeatures(List.of()).stream()
                        .filter(f -> f.qcloudyFeature == TAGS).findFirst().orElseThrow();
                assertEquals(english ? "Hide extra Wolf Slayer tags" : "隐藏狼 Slayer 多余名牌", tags.title);
                assertTrue(tags.description.contains("Packmaster Soul"));
                assertTrue(tags.description.contains(english ? "owner" : "归属"));
                var card = UnifiedModIntegration.buildFeatures(List.of()).stream()
                        .filter(f -> f.qcloudyFeature == FEATURE).findFirst().orElseThrow();
                assertEquals(english ? "Wolf Slayer Helper" : "Wolf Slayer辅助", card.title);
                String[] lines = card.description.split("\n");
                assertEquals(2, lines.length);
                assertTrue(lines[0].contains("Sven T5 P1") && lines[0].contains("P2"));
                assertTrue(lines[0].contains(english ? "possessed wolf" : "附身狼"));
                assertTrue(lines[0].contains(english ? "bright cyan outline" : "亮青色轮廓"));
                assertTrue(lines[0].contains(english ? "outline alone" : "只显示轮廓"));
                assertTrue(lines[1].contains(english ? "invisible boss" : "隐身 Boss"));
                assertTrue(lines[1].contains(english ? "server rules" : "服规风险"));
                assertTrue(lines[1].contains("Gyrokinetic Wand"));
                assertTrue(lines[1].contains(english ? "incorrect predictions" : "预判不准确"));
                String status = ModText.get("wolf.status", "v", "stage", "context", "source", true,
                        "P1=WAITING P2=UNBOUND");
                assertTrue(status.endsWith("true P1=WAITING P2=UNBOUND"));
            }
        } finally {
            ConfigManager.get().language = previous;
        }
    }

    @Test
    void narrowCardsReserveRoomForEveryWrappedLineBeforeTheFooter() {
        for (int n = 2; n <= 24; n++) {
            int height = ConfigScreen.solverCardHeight(n);
            assertTrue(height >= 72);
            assertTrue(24 + n * 10 <= height - 15);
        }
    }
}
