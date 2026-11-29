package cloudy.autume.addition.tracker;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/** Single, local, short-lived checkpoint. No network requests and no selection actions. */
final class PetDungeonRejoinCache {
    static final long MAX_AGE_MS = TimeUnit.MINUTES.toMillis(10);
    private static final long HEARTBEAT_MS = TimeUnit.SECONDS.toMillis(30);
    private static final int MAX_FILE_SIZE = 8_192;
    private static final Gson GSON = new Gson();

    record Dungeon(UUID account, String instance, boolean alpha) {
        Dungeon {
            Objects.requireNonNull(account);
            if (!instance.matches("[a-zA-Z0-9_-]{1,64}")) throw new IllegalArgumentException("Invalid instance");
        }
    }

    private record Entry(Dungeon dungeon, String profile, PetTracker.PetSnapshot pet, long observedAt) {}

    private final Path file;
    private Entry entry;
    private boolean loaded;

    PetDungeonRejoinCache(Path file) {
        this.file = file.toAbsolutePath();
    }

    PetTracker.PetSnapshot restore(Dungeon dungeon, String profile, long now) {
        load();
        if (entry == null) return null;
        long age = now - entry.observedAt();
        if (age < 0 || age >= MAX_AGE_MS || !entry.dungeon().equals(dungeon)) return null;
        if (!entry.profile().isBlank() && !profile.isBlank() && !entry.profile().equalsIgnoreCase(profile)) return null;
        return entry.pet();
    }

    void checkpoint(Dungeon dungeon, String profile, PetTracker.PetSnapshot pet, long now, boolean flush) {
        load();
        if (pet == null) {
            discard(dungeon);
            return;
        }
        if (!validPet(pet)) return;
        if (!flush && entry != null && entry.dungeon().equals(dungeon) && entry.profile().equals(profile)
                && samePet(entry.pet(), pet) && now - entry.observedAt() >= 0
                && now - entry.observedAt() < HEARTBEAT_MS) return;

        entry = new Entry(dungeon, profile, pet, now);
        Path tmp = null;
        try {
            Files.createDirectories(file.getParent());
            tmp = Files.createTempFile(file.getParent(), "qca-pet-rejoin-", ".tmp");
            Files.writeString(tmp, GSON.toJson(entry));
            try {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ignored) {
            // The current process can still use the in-memory checkpoint.
        } finally {
            if (tmp != null) try {
                Files.deleteIfExists(tmp);
            } catch (IOException ignored) { }
        }
    }

    void discard(Dungeon dungeon) {
        load();
        if (entry == null || !entry.dungeon().equals(dungeon)) return;
        entry = null;
        try {
            Files.deleteIfExists(file);
        } catch (IOException ignored) { }
    }

    private void load() {
        if (loaded) return;
        loaded = true;
        try {
            if (!Files.isRegularFile(file) || Files.size(file) > MAX_FILE_SIZE) return;
            Entry saved = GSON.fromJson(Files.readString(file), Entry.class);
            if (saved != null && saved.dungeon() != null && saved.profile() != null
                    && saved.profile().length() <= 64 && saved.observedAt() > 0 && validPet(saved.pet())) {
                entry = saved;
            }
        } catch (IOException | JsonParseException ignored) {
            // Empty, old, or damaged local data is not active-pet evidence.
        }
    }

    private static boolean samePet(PetTracker.PetSnapshot first, PetTracker.PetSnapshot second) {
        return first.name().equals(second.name()) && first.level().equals(second.level())
                && first.instanceId().equals(second.instanceId()) && first.tier() == second.tier();
    }

    private static boolean validPet(PetTracker.PetSnapshot pet) {
        return pet != null && pet.name() != null && pet.name().matches("[\\p{L}\\d_ -]{1,80}")
                && pet.level() != null && pet.level().matches("(?:[0-9,]{1,8}|\\?)")
                && bounded(pet.currentXp()) && bounded(pet.nextXp()) && bounded(pet.percentage())
                && bounded(pet.overflowXp()) && pet.instanceId().matches("[a-zA-Z0-9-]{0,64}");
    }

    private static boolean bounded(String value) {
        return value != null && value.length() <= 32 && value.matches("[0-9,.kKmMbBtT]*");
    }
}
