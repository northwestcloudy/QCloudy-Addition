package cloudy.autume.addition.hunting;

import cloudy.autume.addition.config.ModConfig;
import cloudy.autume.addition.tracker.IslandArea;
import com.google.gson.Gson;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

final class HuntingWorldRendererTest {
    private static final Map<IslandArea, Integer> COUNTS = Map.of(
            IslandArea.HUB, 81, IslandArea.GOLEMFORGE, 15, IslandArea.DEEP_CAVERNS, 22,
            IslandArea.TORRHUS_CANYON, 12, IslandArea.CRITTER_SAFARI, 4);

    @Test
    void rendersAndConfirmsFromTheSameFiveDistinctIslandLists() {
        for (var area : IslandArea.values()) {
            var souls = FairySoulWaypoint.forArea(area);
            assertEquals(COUNTS.getOrDefault(area, 0), souls.size(), area.name());
            assertEquals(souls.size(), souls.stream().map(FairySoulWaypoint::pos).distinct().count());
            for (var soul : souls) {
                Vec3 center = Vec3.atCenterOf(soul.pos());
                assertTrue(soul.beamBounds().contains(center));
                assertTrue(soul.beamBounds().contains(center.add(0, 318, 0)));
                var click = new HuntingTracker.SoulClick(soul, "apple", 10);
                assertSame(soul, HuntingTracker.matchFairySoul(area, center, "apple", click, 12));
            }
        }
    }

    @Test
    void usesPostReworkCoordinatesAndKeepsOldIslandKeys() {
        assertListed(IslandArea.HUB, 92, 84, 36);
        assertListed(IslandArea.HUB, -92, 41, -114);
        assertListed(IslandArea.HUB, 92, 58, -38);
        assertListed(IslandArea.GOLEMFORGE, -9, 54, -253);
        assertListed(IslandArea.GOLEMFORGE, 68, 70, -326);
        assertListed(IslandArea.DEEP_CAVERNS, -48, 202, -463);
        assertListed(IslandArea.DEEP_CAVERNS, -45, 12, -408);
        assertListed(IslandArea.TORRHUS_CANYON, -618, 125, 179);
        assertListed(IslandArea.CRITTER_SAFARI, -162, 60, 63);
        assertListed(IslandArea.CRITTER_SAFARI, -75, 40, -32);
        BlockPos pos = new BlockPos(5, 106, 18);
        assertEquals("CRITTER_SAFARI:5,106,18", FairySoulWaypoint.key(IslandArea.CRITTER_SAFARI, pos));
        assertEquals("TORRHUS_CANYON:5,106,18", FairySoulWaypoint.key(IslandArea.TORRHUS_CANYON, pos));
        assertNull(HuntingTracker.matchFairySoul(IslandArea.DEEP_CAVERNS, new Vec3(9, 170, 44), "apple", null, 1));
    }

    @Test
    void adjacentHubSoulsRequireTheActualRecentClickOnTheSameProfile() {
        var a = assertListed(IslandArea.HUB, 36, 66, -35);
        var b = assertListed(IslandArea.HUB, 38, 67, -36);
        Vec3 player = Vec3.atCenterOf(a.pos());
        var clickedB = new HuntingTracker.SoulClick(b, "peach", 100);
        assertSame(b, HuntingTracker.matchFairySoul(IslandArea.HUB, player, "peach", clickedB, 102));
        assertNull(HuntingTracker.matchFairySoul(IslandArea.HUB, player, "peach", null, 103));
        assertNull(HuntingTracker.matchFairySoul(IslandArea.HUB, player, "pear", clickedB, 104));
        assertNull(HuntingTracker.matchFairySoul(IslandArea.HUB, player, "peach", clickedB, 141));
        assertNull(HuntingTracker.matchFairySoul(IslandArea.GOLEMFORGE, player, "peach", clickedB, 102));
    }

    @Test
    void unambiguousConfirmationStillUsesTheOriginalTenBlockBound() {
        var soul = assertListed(IslandArea.DEEP_CAVERNS, -48, 202, -463);
        Vec3 center = Vec3.atCenterOf(soul.pos());
        assertNull(HuntingTracker.matchFairySoul(IslandArea.DEEP_CAVERNS, center,
                "pear", new HuntingTracker.SoulClick(soul, "peach", 24), 25));
        assertSame(soul, HuntingTracker.matchFairySoul(IslandArea.DEEP_CAVERNS,
                center.add(0, 0, 9.9), "peach", null, 25));
        assertNull(HuntingTracker.matchFairySoul(IslandArea.DEEP_CAVERNS, center.add(0, 0, 10),
                "peach", new HuntingTracker.SoulClick(soul, "peach", 24), 25));
        assertNull(HuntingTracker.matchFairySoul(IslandArea.NONE, center, "peach", null, 25));
    }

    @Test
    void savingAndReloadingAllFiveIslandsDoesNotTruncateTheProfileAt64() {
        var config = new ModConfig();
        config.normalize();
        assertFalse(config.hunting.fairySoulWaypoints);
        config.hunting.fairySoulWaypoints = true;
        Set<String> all = new LinkedHashSet<>();
        for (var area : IslandArea.values()) {
            for (var soul : FairySoulWaypoint.forArea(area)) all.add(soul.key());
        }
        assertEquals(134, all.size());
        config.hunting.foundFairySoulsByProfile.put("Peach", new LinkedHashSet<>(all));
        config.hunting.foundFairySoulsByProfile.put("Pear", Set.of("CRITTER_SAFARI:5,106,18"));
        config.normalize();
        Gson gson = new Gson();
        ModConfig loaded = gson.fromJson(gson.toJson(config), ModConfig.class);
        loaded.normalize();
        assertTrue(loaded.hunting.fairySoulWaypoints);
        assertEquals(all, loaded.hunting.foundFairySoulsByProfile.get("peach"));
        assertEquals(Set.of("CRITTER_SAFARI:5,106,18"), loaded.hunting.foundFairySoulsByProfile.get("pear"));
    }

    private static FairySoulWaypoint assertListed(IslandArea area, int x, int y, int z) {
        var pos = new BlockPos(x, y, z);
        return FairySoulWaypoint.forArea(area).stream().filter(s -> s.pos().equals(pos)).findFirst().orElseThrow();
    }
}
