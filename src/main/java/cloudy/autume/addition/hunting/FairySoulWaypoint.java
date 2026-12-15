package cloudy.autume.addition.hunting;

import cloudy.autume.addition.tracker.IslandArea;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

import java.util.Arrays;
import java.util.List;

/** One immutable catalog for rendering and collection. See THIRD_PARTY_NOTICES for coordinate sources. */
record FairySoulWaypoint(BlockPos pos, String key, AABB beamBounds) {
    private static final List<FairySoulWaypoint> HUB = points(IslandArea.HUB,
            new BlockPos(18, 68, -3), new BlockPos(36, 66, -35), new BlockPos(38, 67, -36),
            new BlockPos(-39, 56, -11), new BlockPos(-15, 87, -52), new BlockPos(-34, 86, -35),
            new BlockPos(-15, 101, -76), new BlockPos(12, 87, -66), new BlockPos(66, 98, -60),
            new BlockPos(12, 65, 130), new BlockPos(190, 90, 112), new BlockPos(151, 56, 129),
            new BlockPos(80, 66, 26), new BlockPos(-64, 77, -72), new BlockPos(-117, 73, -163),
            new BlockPos(-127, 75, -185), new BlockPos(-77, 74, -152), new BlockPos(-92, 41, -114),
            new BlockPos(15, 82, -127), new BlockPos(8, 64, -137), new BlockPos(-11, 73, -164),
            new BlockPos(-3, 79, -147), new BlockPos(127, 81, -33), new BlockPos(92, 58, -38),
            new BlockPos(89, 91, -4), new BlockPos(63, 72, -54), new BlockPos(82, 97, -139),
            new BlockPos(87, 68, -154), new BlockPos(136, 74, -105), new BlockPos(61, 80, -139),
            new BlockPos(54, 86, -136), new BlockPos(-106, 85, -22), new BlockPos(-116, 73, -20),
            new BlockPos(-188, 79, -56), new BlockPos(49, 77, 93), new BlockPos(45, 117, 94),
            new BlockPos(44, 121, 88), new BlockPos(41, 106, 101), new BlockPos(45, 148, 98),
            new BlockPos(76, 84, 59), new BlockPos(147, 60, 141), new BlockPos(123, 68, 152),
            new BlockPos(185, 62, 149), new BlockPos(145, 69, 173), new BlockPos(82, 61, 196),
            new BlockPos(78, 109, 87), new BlockPos(132, 144, 114), new BlockPos(103, 67, 110),
            new BlockPos(119, 119, 124), new BlockPos(-183, 80, 29), new BlockPos(-166, 79, 93),
            new BlockPos(-133, 74, 133), new BlockPos(-152, 67, 123), new BlockPos(-195, 55, 153),
            new BlockPos(-191, 102, 109), new BlockPos(-245, 75, 149), new BlockPos(-248, 74, 125),
            new BlockPos(-261, 56, 115), new BlockPos(-260, 96, 48), new BlockPos(-262, 102, 67),
            new BlockPos(-259, 114, 85), new BlockPos(-229, 123, 84), new BlockPos(-252, 132, 51),
            new BlockPos(-207, 100, 66), new BlockPos(-214, 103, 89), new BlockPos(-233, 86, 84),
            new BlockPos(-48, 117, 129), new BlockPos(-60, 107, 33), new BlockPos(-56, 115, 58),
            new BlockPos(-50, 132, 62), new BlockPos(27, 84, 83), new BlockPos(9, 104, 64),
            new BlockPos(12, 134, 72), new BlockPos(-52, 161, 73), new BlockPos(-21, 156, 69),
            new BlockPos(-22, 167, 66), new BlockPos(10, 178, 52), new BlockPos(-38, 194, 65),
            new BlockPos(-9, 188, 70), new BlockPos(-3, 193, 62), new BlockPos(92, 84, 36));

    private static final List<FairySoulWaypoint> GOLEMFORGE = points(IslandArea.GOLEMFORGE,
            new BlockPos(3, 89, -287), new BlockPos(5, 115, -309), new BlockPos(20, 74, -293),
            new BlockPos(-9, 54, -253), new BlockPos(-1, 61, -270), new BlockPos(8, 80, -306),
            new BlockPos(-56, 81, -270), new BlockPos(-80, 70, -263), new BlockPos(-71, 43, -270),
            new BlockPos(-45, 79, -330), new BlockPos(-64, 92, -360), new BlockPos(-59, 116, -342),
            new BlockPos(68, 70, -326), new BlockPos(48, 100, -305), new BlockPos(41, 62, -330));

    private static final List<FairySoulWaypoint> DEEP_CAVERNS = points(IslandArea.DEEP_CAVERNS,
            new BlockPos(-48, 202, -463), new BlockPos(-24, 106, -393), new BlockPos(-20, 118, -438),
            new BlockPos(14, 107, -477), new BlockPos(-79, 98, -441), new BlockPos(-66, 121, -477),
            new BlockPos(-3, 116, -502), new BlockPos(-47, 95, -508), new BlockPos(-23, 79, -458),
            new BlockPos(-29, 75, -491), new BlockPos(-24, 74, -508), new BlockPos(-71, 87, -422),
            new BlockPos(-53, 49, -456), new BlockPos(-67, 55, -501), new BlockPos(22, 56, -485),
            new BlockPos(-13, 49, -507), new BlockPos(-12, 42, -426), new BlockPos(-32, 17, -464),
            new BlockPos(-82, 18, -453), new BlockPos(-70, 19, -514), new BlockPos(-45, 12, -408),
            new BlockPos(4, 17, -490));

    private static final List<FairySoulWaypoint> TORRHUS_CANYON = points(IslandArea.TORRHUS_CANYON,
            new BlockPos(-618, 125, 179), new BlockPos(-603, 167, 234), new BlockPos(-706, 98, 142),
            new BlockPos(-565, 136, 243), new BlockPos(-640, 90, 158), new BlockPos(-677, 102, 262),
            new BlockPos(-627, 122, 285), new BlockPos(-567, 81, 272), new BlockPos(-554, 94, 256),
            new BlockPos(-678, 62, 258), new BlockPos(-711, 59, 290), new BlockPos(-727, 125, 152));

    private static final List<FairySoulWaypoint> CRITTER_SAFARI = points(IslandArea.CRITTER_SAFARI,
            new BlockPos(5, 106, 18), new BlockPos(-162, 60, 63), new BlockPos(-75, 40, -32),
            new BlockPos(40, 63, -14));

    static List<FairySoulWaypoint> forArea(IslandArea area) {
        return switch (area) {
            case HUB -> HUB;
            case GOLEMFORGE -> GOLEMFORGE;
            case DEEP_CAVERNS -> DEEP_CAVERNS;
            case TORRHUS_CANYON -> TORRHUS_CANYON;
            case CRITTER_SAFARI -> CRITTER_SAFARI;
            default -> List.of();
        };
    }

    // Build the profile-independent keys and full beam bounds once, outside the frame loop.
    private static List<FairySoulWaypoint> points(IslandArea area, BlockPos... positions) {
        return Arrays.stream(positions).map(pos -> new FairySoulWaypoint(pos,
                key(area, pos), new AABB(pos).expandTowards(0, HuntingWorldRenderer.BEACON_HEIGHT - 1, 0))).toList();
    }

    static String key(IslandArea area, BlockPos pos) {
        return area.name() + ":" + pos.getX() + "," + pos.getY() + "," + pos.getZ();
    }
}
