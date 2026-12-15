package cloudy.autume.addition.config;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.function.BooleanSupplier;

/** Imports the current instance's appearance settings. Either Fabric client entrypoint can run first. */
public final class PlayerVisualMigration {
    private static final Logger LOGGER = LoggerFactory.getLogger("QCloudy_Addition/Appearance");
    private static final Gson GSON = new Gson();
    private static final String SOURCE = "com.northwestcloudymac.dynamicplayermodel.config.PlayerScaleConfig";
    private static boolean initialized;
    private static boolean loaded;
    private static boolean takenOver;
    private static boolean sourceStarting;

    private PlayerVisualMigration() {}

    public static void initialize() {
        if (!loadOnce() || FabricLoader.getInstance().isModLoaded("dynamic_player_model")) return;
        Path file = sourcePath();
        if (!Files.isRegularFile(file)) return;
        try {
            sync(ConfigManager.get(), read(file), ConfigManager::trySave);
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("Cannot import the player appearance file, keeping QCA settings", e);
        }
    }

    private static boolean loadOnce() {
        if (!initialized) {
            loaded = ConfigManager.tryLoad();
            initialized = true;
        }
        return loaded;
    }

    private static Path sourcePath() {
        return FabricLoader.getInstance().getConfigDir().resolve("dynamic_player_model.json");
    }

    public static boolean imported() {
        String hash = ConfigManager.get().playerVisualSourceHash;
        return hash != null && !hash.isEmpty();
    }

    public static boolean takenOver() {
        return takenOver;
    }

    public static void sourceStarting(boolean value) {
        sourceStarting = value;
    }

    public static boolean keepSourceFile() {
        return sourceStarting || takenOver;
    }

    /** Runs after the source has loaded its settings but before it installs its controls. */
    public static boolean takeOver() {
        if (takenOver) return true;
        if (!loadOnce()) return false;
        try {
            Class<?> type = Class.forName(SOURCE);
            Object live = type.getMethod("get").invoke(null);
            var enabled = type.getField("enabled");
            var view = type.getField("viewModelEnabled");
            var maps = type.getField("twoHandedMaps");
            // Check the original before accepting a fallback generated for a corrupt file.
            Path file = sourcePath();
            boolean hasFile = Files.isRegularFile(file);
            if (hasFile) read(file);
            PlayerVisualSettings snapshot = decode(GSON.toJsonTree(live).getAsJsonObject());
            if ((hasFile || !imported()) && !sync(ConfigManager.get(), snapshot, ConfigManager::trySave)) return false;

            // The map grip check runs even with the view switch off. True passes vanilla through.
            enabled.setBoolean(live, false);
            view.setBoolean(live, false);
            maps.setBoolean(live, true);
            takenOver = true;
            return true;
        } catch (ReflectiveOperationException | IOException | RuntimeException | LinkageError e) {
            LOGGER.warn("Player appearance transfer failed, leaving control with the existing renderer", e);
            return false;
        }
    }

    static PlayerVisualSettings read(Path file) throws IOException {
        try (var reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            return decode(JsonParser.parseReader(reader).getAsJsonObject());
        }
    }

    static boolean sync(ModConfig target, PlayerVisualSettings source, BooleanSupplier save) {
        String hash;
        try {
            byte[] bytes = GSON.toJson(source).getBytes(StandardCharsets.UTF_8);
            hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
        if (hash.equals(target.playerVisualSourceHash)) return true;
        PlayerVisualSettings previous = target.playerVisuals;
        String oldHash = target.playerVisualSourceHash;
        target.playerVisuals = source;
        target.playerVisualSourceHash = hash;
        boolean saved = false;
        try {
            saved = save.getAsBoolean();
            return saved;
        } finally {
            if (!saved) {
                target.playerVisuals = previous;
                target.playerVisualSourceHash = oldHash;
            }
        }
    }

    static PlayerVisualSettings decode(JsonObject data) {
        if (!data.has("enabled") && !data.has("bodyScale") && !data.has("viewModelEnabled")) {
            throw new IllegalArgumentException("Unrecognized player appearance file");
        }
        int version = 0;
        if (data.has("configVersion")) {
            var value = data.getAsJsonPrimitive("configVersion");
            if (!value.isNumber()) throw new IllegalArgumentException("Invalid appearance version");
            version = value.getAsBigDecimal().intValueExact();
        }
        if (version < 0 || version > 4) throw new IllegalArgumentException("Unsupported appearance version");
        var out = new PlayerVisualSettings();
        out.modelEnabled = flag(data, "enabled", true);
        out.ownPlayer = flag(data, "scaleOwnPlayer", true);
        out.otherPlayers = flag(data, "scaleOtherPlayers", false);
        out.scaleHeldItems = flag(data, "scaleHeldItems", true);
        out.scaleArmor = version >= 3 && flag(data, "scaleArmor", false);
        out.headPercent = number(data, "headScale", 100, 100);
        out.bodyPercent = number(data, "bodyScale", 100, 45);
        out.viewEnabled = true;
        if (version >= 2) {
            out.viewEnabled = flag(data, "viewModelEnabled", true);
            out.compactEmptyHand = flag(data, "compactEmptyHands", true);
            out.hideEmptyHand = flag(data, "hideEmptyHands", false);
            out.twoHandedMaps = version < 4 || flag(data, "twoHandedMaps", true);
            out.emptyHandPercent = number(data, "emptyHandScale", 100, 82);
            hand(data, "main", out.main);
            hand(data, "off", out.off);
        }
        out.normalize();
        return out;
    }

    private static void hand(JsonObject data, String prefix, PlayerVisualSettings.Hand hand) {
        hand.scalePercent = number(data, prefix + "HandScale", 100, 100);
        hand.x = number(data, prefix + "PositionX", 100, 0);
        hand.y = number(data, prefix + "PositionY", 100, 0);
        hand.z = number(data, prefix + "PositionZ", 100, 0);
        hand.pitch = number(data, prefix + "RotationX", 1, 0);
        hand.yaw = number(data, prefix + "RotationY", 1, 0);
        hand.roll = number(data, prefix + "RotationZ", 1, 0);
    }

    private static boolean flag(JsonObject data, String key, boolean fallback) {
        if (!data.has(key)) return fallback;
        var value = data.getAsJsonPrimitive(key);
        if (!value.isBoolean()) throw new IllegalArgumentException("Invalid flag " + key);
        return value.getAsBoolean();
    }

    private static int number(JsonObject data, String key, int multiplier, int fallback) {
        if (!data.has(key)) return fallback;
        var value = data.getAsJsonPrimitive(key);
        if (!value.isNumber() || !Float.isFinite(value.getAsFloat())) {
            throw new IllegalArgumentException("Invalid number " + key);
        }
        return Math.round(value.getAsFloat() * multiplier);
    }
}
