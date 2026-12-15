package cloudy.autume.addition.config;

import cloudy.autume.addition.config.UnifiedModIntegration.NativeSetting;
import cloudy.autume.addition.config.UnifiedModIntegration.ValueKind;
import cloudy.autume.addition.i18n.ModText;
import cloudy.autume.addition.render.PlayerVisuals;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

final class PlayerVisualOptions {
    private PlayerVisualOptions() {}

    static boolean managedExternally(ConfigScreen.Feature feature) {
        return (feature == ConfigScreen.Feature.PLAYER_PROPORTIONS && PlayerVisuals.modelManagedExternally())
                || (feature == ConfigScreen.Feature.FIRST_PERSON_VIEW && PlayerVisuals.viewManagedExternally());
    }

    static boolean available(String id, PlayerVisualSettings config) {
        return switch (id) {
            case "compact_empty" -> !config.hideEmptyHand;
            case "empty_scale" -> !config.hideEmptyHand && config.compactEmptyHand;
            default -> true;
        };
    }

    static List<NativeSetting> rows(ConfigScreen.Feature feature, PlayerVisualSettings config) {
        if (feature == ConfigScreen.Feature.PLAYER_PROPORTIONS) {
            return List.of(
                    toggle("own", () -> config.ownPlayer, v -> config.ownPlayer = v),
                    toggle("others", () -> config.otherPlayers, v -> config.otherPlayers = v),
                    slider("head", 5, 100, () -> config.headPercent, v -> config.headPercent = v),
                    slider("body", 5, 100, () -> config.bodyPercent, v -> config.bodyPercent = v),
                    toggle("held_items", () -> config.scaleHeldItems, v -> config.scaleHeldItems = v),
                    toggle("armor", () -> config.scaleArmor, v -> config.scaleArmor = v));
        }
        List<NativeSetting> rows = new ArrayList<>();
        rows.add(toggle("hide_empty", () -> config.hideEmptyHand, v -> config.hideEmptyHand = v));
        rows.add(toggle("compact_empty", () -> config.compactEmptyHand, v -> config.compactEmptyHand = v));
        rows.add(slider("empty_scale", 50, 100, () -> config.emptyHandPercent, v -> config.emptyHandPercent = v));
        rows.add(toggle("two_handed_maps", () -> config.twoHandedMaps, v -> config.twoHandedMaps = v));
        addHand(rows, "main", config.main);
        addHand(rows, "off", config.off);
        return rows;
    }

    private static void addHand(List<NativeSetting> rows, String key, PlayerVisualSettings.Hand hand) {
        rows.add(slider(key + ".scale", 1, 100, () -> hand.scalePercent, v -> hand.scalePercent = v));
        rows.add(slider(key + ".x", -50, 50, () -> hand.x, v -> hand.x = v));
        rows.add(slider(key + ".y", -50, 50, () -> hand.y, v -> hand.y = v));
        rows.add(slider(key + ".z", -50, 50, () -> hand.z, v -> hand.z = v));
        rows.add(slider(key + ".pitch", -45, 45, () -> hand.pitch, v -> hand.pitch = v));
        rows.add(slider(key + ".yaw", -45, 45, () -> hand.yaw, v -> hand.yaw = v));
        rows.add(slider(key + ".roll", -45, 45, () -> hand.roll, v -> hand.roll = v));
    }

    private static NativeSetting toggle(String key, Supplier<Boolean> get, Consumer<Boolean> set) {
        return new NativeSetting(key, label(key), ValueKind.BOOLEAN, null, null, new UnifiedModIntegration.ValueAccess() {
            @Override public Object get() { return get.get(); }
            @Override public void set(Object value) { set.accept((Boolean) value); }
        });
    }

    private static NativeSetting slider(String key, double min, double max, Supplier<Integer> get, Consumer<Integer> set) {
        return new NativeSetting(key, label(key), ValueKind.INTEGER, min, max, new UnifiedModIntegration.ValueAccess() {
            @Override public Object get() { return get.get(); }
            @Override public void set(Object value) { set.accept(((Number) value).intValue()); }
        });
    }

    private static String label(String key) {
        return ModText.get("config.player_visuals." + key);
    }
}
