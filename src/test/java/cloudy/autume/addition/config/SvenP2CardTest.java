package cloudy.autume.addition.config;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

final class SvenP2CardTest {
    private static final ConfigScreen.Feature FEATURE = ConfigScreen.Feature.WOLF_SVEN_P2;

    @Test
    void toggleIsIndependentOffByDefaultAndPersists() {
        Gson gson = new Gson();
        ModConfig config = gson.fromJson("{\"wolfSlayer\":{\"enabled\":true,\"bossHighlight\":true}}", ModConfig.class);
        config.normalize();
        assertFalse(FEATURE.enabled(config));
        assertFalse(FEATURE.hasSettings());
        assertNull(FEATURE.hudType());
        assertEquals(ConfigScreen.FeatureGroup.WOLF_SLAYER, FEATURE.group);
        FEATURE.toggle(config);
        var restored = gson.fromJson(gson.toJson(config), ModConfig.class);
        assertTrue(FEATURE.enabled(restored));
        ConfigScreen.Feature.WOLF_HIGHLIGHT.toggle(restored);
        assertTrue(FEATURE.enabled(restored));
        FEATURE.toggle(restored);
        assertFalse(FEATURE.enabled(restored));
        assertFalse(restored.wolfSlayer.anyHighlight());
        assertFalse(restored.wolfSlayer.bossHighlight);
    }

    @Test
    void removedMasterMigratesOnceAndNeverBlocksTheTwoRemainingCards() {
        var gson = new Gson();
        var config = gson.fromJson("""
                {"wolfSlayer":{"enabled":false,"bossHighlight":true,"svenP2Solver":true}}
                """, ModConfig.class);
        config.normalize();
        assertFalse(config.wolfSlayer.anyHighlight());
        FEATURE.toggle(config);
        config.normalize();
        assertTrue(config.wolfSlayer.svenP2Solver);
        assertFalse(config.wolfSlayer.bossHighlight);
        var cards = java.util.Arrays.stream(ConfigScreen.Feature.values())
                .filter(f -> f.group == ConfigScreen.FeatureGroup.WOLF_SLAYER).toList();
        assertEquals(List.of(ConfigScreen.Feature.WOLF_HIGHLIGHT, FEATURE), cards);
        for (var card : cards) {
            assertNull(card.hudType());
            assertFalse(card.hasSettings());
        }
    }

    @Test
    void bothLanguagesPutPurposeAndGyroWarningInDisplayedCardDescription() {
        String previous = ConfigManager.get().language;
        try {
            for (String locale : List.of("en_us", "zh_cn")) {
                ConfigManager.get().language = locale;
                var card = UnifiedModIntegration.buildFeatures(List.of()).stream()
                        .filter(f -> f.qcloudyFeature == FEATURE).findFirst().orElseThrow();
                assertTrue(card.title.contains("Sven T5 P2"));
                String[] lines = card.description.split("\n");
                assertEquals(2, lines.length);
                assertTrue(lines[0].contains(locale.equals("en_us") ? "possessed wolf" : "立即高亮被附身的狼"));
                assertTrue(lines[0].contains(locale.equals("en_us") ? "bright cyan outline" : "亮青色轮廓"));
                assertTrue(lines[1].contains(locale.equals("en_us") ? "invisible boss" : "隐身 Boss"));
                assertTrue(lines[1].contains(locale.equals("en_us") ? "server rules" : "服规风险"));
                assertTrue(lines[1].contains("Gyrokinetic Wand"));
                assertTrue(lines[1].contains(locale.equals("en_us") ? "incorrect predictions" : "预判不准确"));
            }
        } finally {
            ConfigManager.get().language = previous;
        }
    }

    @Test
    void narrowCardsReserveRoomForEveryWrappedLineBeforeTheFooter() {
        for (int n = 2; n <= 12; n++) {
            int height = ConfigScreen.solverCardHeight(n);
            assertTrue(height >= 72);
            assertTrue(24 + n * 10 <= height - 15);
        }
    }
}
