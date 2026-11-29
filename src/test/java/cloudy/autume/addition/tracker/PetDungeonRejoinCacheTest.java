package cloudy.autume.addition.tracker;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PetDungeonRejoinCacheTest {
    private static final long NOW = 1_000_000L;
    private static final UUID ACCOUNT = UUID.fromString("00000000-0000-4000-8000-000000000001");
    private static final PetDungeonRejoinCache.Dungeon DUNGEON =
            new PetDungeonRejoinCache.Dungeon(ACCOUNT, "mini123A", false);
    private static final PetTracker.PetSnapshot YETI =
            new PetTracker.PetSnapshot("Baby Yeti", "100", "", "", "", true, "150k", 0xFFAA00,
                    PetTier.LEGENDARY, "yeti-123");

    @TempDir Path temp;
    private Path file;

    @BeforeEach
    void configure() {
        PetTracker.reset();
        PetSkinTracker.reset();
        file = temp.resolve("qcloudy-pet-rejoin.json");
    }

    private PetDungeonRejoinCache cache() {
        return new PetDungeonRejoinCache(file);
    }

    @Test
    void onlyTheAuthoritativeDungeonModeSuppliesARejoinKey() {
        assertEquals(DUNGEON, PetTracker.dungeonKey(ACCOUNT, true, "dungeon", "mini123A", false));
        assertNull(PetTracker.dungeonKey(ACCOUNT, true, "dungeon_hub", "mini123A", false));
        assertNull(PetTracker.dungeonKey(ACCOUNT, false, "dungeon", "mini123A", false));
        assertNull(PetTracker.dungeonKey(ACCOUNT, true, "dungeon", "", false));
    }

    @Test
    void diskCheckpointSurvivesRestartAndMissingProfileLabelInTheDungeon() {
        cache().checkpoint(DUNGEON, "Apple", YETI, NOW, false);
        var freshClient = cache();
        assertEquals(YETI, freshClient.restore(DUNGEON, "", NOW + 12_000));
        assertEquals(YETI, freshClient.restore(DUNGEON, "APPLE", NOW + 12_000));
    }

    @Test
    void neverReusesAcrossAccountsDungeonInstancesNetworksOrDifferentKnownProfiles() {
        var cache = cache();
        cache.checkpoint(DUNGEON, "Apple", YETI, NOW, false);
        assertNull(cache.restore(new PetDungeonRejoinCache.Dungeon(UUID.randomUUID(), "mini123A", false),
                "Apple", NOW + 1));
        assertNull(cache.restore(new PetDungeonRejoinCache.Dungeon(ACCOUNT, "mini123B", false), "Apple", NOW + 1));
        assertNull(cache.restore(new PetDungeonRejoinCache.Dungeon(ACCOUNT, "mini123A", true), "Apple", NOW + 1));
        assertNull(cache.restore(DUNGEON, "Pear", NOW + 1));
    }

    @Test
    void expiredOrFutureCheckpointIsNotEvidence() {
        cache().checkpoint(DUNGEON, "", YETI, NOW, false);
        var fresh = cache();
        assertNull(fresh.restore(DUNGEON, "", NOW - 1));
        assertEquals(YETI, fresh.restore(DUNGEON, "", NOW + PetDungeonRejoinCache.MAX_AGE_MS - 1));
        assertNull(fresh.restore(DUNGEON, "", NOW + PetDungeonRejoinCache.MAX_AGE_MS));
    }

    @Test
    void cacheDoesNotRefreshTimestampJustByRestoring() {
        var cache = cache();
        cache.checkpoint(DUNGEON, "Apple", YETI, NOW, false);
        PetTracker.reconcileDungeonRejoin(cache, DUNGEON, NOW + 20_000);
        assertTrue(PetTracker.recoveredFromRejoin());
        assertEquals(YETI, PetTracker.current());
        PetTracker.reconcileDungeonRejoin(cache, DUNGEON, NOW + PetDungeonRejoinCache.MAX_AGE_MS);
        assertFalse(PetTracker.recoveredFromRejoin());
        assertNull(PetTracker.current());
    }

    @Test
    void confirmedNoPetSuppressesRecoveryAndRemovesCheckpoint() {
        var cache = cache();
        cache.checkpoint(DUNGEON, "Apple", YETI, NOW, false);
        PetTracker.updateFromTab(List.of("Pet:", "No pet selected"));
        PetTracker.reconcileDungeonRejoin(cache, DUNGEON, NOW + 1);
        assertNull(PetTracker.current());
        assertFalse(PetTracker.recoveredFromRejoin());
        assertFalse(Files.exists(file));
    }

    @Test
    void liveChangeImmediatelyReplacesRecoveredStateAndItsDiskEntry() {
        var cache = cache();
        long now = System.currentTimeMillis();
        cache.checkpoint(DUNGEON, "Apple", YETI, now, false);
        PetTracker.observeProfile("Apple");
        PetTracker.reconcileDungeonRejoin(cache, DUNGEON, now + 1);
        assertTrue(PetTracker.recoveredFromRejoin());
        PetTracker.updateFromChat("Autopet equipped your [Lvl 91] Spirit! VIEW RULE");
        assertFalse(PetTracker.recoveredFromRejoin());
        assertEquals("Spirit", PetTracker.current().name());
        assertEquals("Spirit", cache().restore(DUNGEON, "Apple", System.currentTimeMillis() + 1).name());

        PetTracker.updateFromChat("You despawned your Spirit!");
        assertNull(PetTracker.current());
        assertFalse(Files.exists(file));
    }

    @Test
    void recoveredPetIsClearedOnLeavingDungeonWithoutErasingOtherActiveState() {
        var cache = cache();
        cache.checkpoint(DUNGEON, "Apple", YETI, NOW, false);
        PetTracker.reconcileDungeonRejoin(cache, DUNGEON, NOW + 1);
        PetTracker.reconcileDungeonRejoin(cache, null, NOW + 2);
        assertNull(PetTracker.current());
        PetTracker.updateFromChat("You summoned your Spirit!");
        PetTracker.onWorldChange();
        assertEquals("Spirit", PetTracker.current().name());
    }

    @Test
    void damagedOrOversizedLocalFileIsIgnored() throws Exception {
        Files.writeString(file, "{");
        assertNull(cache().restore(DUNGEON, "Apple", NOW));
        Files.writeString(file, "x".repeat(9_000));
        assertNull(cache().restore(DUNGEON, "Apple", NOW));
    }
}
