package cloudy.autume.addition.tracker;

import net.minecraft.ChatFormatting;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Reads the sidebar's visible name components, including custom-font Unicode glyphs. */
final class SidebarScoreboardReader {
    private static final int MAX_VISIBLE_ENTRIES = 15;
    private static final Comparator<PlayerScoreEntry> DISPLAY_ORDER =
            Comparator.comparingInt(PlayerScoreEntry::value).reversed()
                    .thenComparing(PlayerScoreEntry::owner, String.CASE_INSENSITIVE_ORDER);

    private SidebarScoreboardReader() {
    }

    static List<String> read(Scoreboard scoreboard, String localScoreboardName) {
        Objective objective = displayedObjective(scoreboard, localScoreboardName);
        if (objective == null) return List.of();

        List<String> lines = new ArrayList<>();
        lines.add(plain(objective.getDisplayName().getString()));
        scoreboard.listPlayerScores(objective).stream()
                .filter(entry -> !entry.isHidden())
                .sorted(DISPLAY_ORDER)
                .limit(MAX_VISIBLE_ENTRIES)
                // Match Gui's displayed name: a score display-name override
                // replaces its owner, then the player's team decorates it.
                .map(entry -> PlayerTeam.formatNameForTeam(
                        scoreboard.getPlayersTeam(entry.owner()), entry.ownerName()).getString())
                .map(SidebarScoreboardReader::plain)
                .filter(line -> !line.isEmpty())
                .forEach(lines::add);
        return List.copyOf(lines);
    }

    private static Objective displayedObjective(Scoreboard scoreboard, String localScoreboardName) {
        if (scoreboard == null) return null;
        PlayerTeam team = localScoreboardName == null ? null
                : scoreboard.getPlayersTeam(localScoreboardName);
        if (team != null && team.getColor().isColor()) {
            // Vanilla team-color sidebars occupy slots 3..18, in color-id order.
            // The numeric slot lookup is shared by both supported MC targets.
            DisplaySlot slot = DisplaySlot.BY_ID.apply(3 + team.getColor().getId());
            Objective colored = scoreboard.getDisplayObjective(slot);
            if (colored != null) return colored;
        }
        return scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
    }

    private static String plain(String text) {
        String stripped = ChatFormatting.stripFormatting(text);
        return stripped == null ? "" : stripped.trim();
    }
}
