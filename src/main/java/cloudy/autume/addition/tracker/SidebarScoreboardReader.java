package cloudy.autume.addition.tracker;

import cloudy.autume.addition.compat.MinecraftClientCompat;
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
        return read(scoreboard, localScoreboardName, false);
    }

    static List<String> questRows(Scoreboard scoreboard, String localScoreboardName) {
        return read(scoreboard, localScoreboardName, true);
    }

    private static List<String> read(Scoreboard scoreboard, String localScoreboardName, boolean quest) {
        Objective objective = displayedObjective(scoreboard, localScoreboardName);
        if (objective == null) return List.of();

        List<String> lines = new ArrayList<>();
        lines.add(plain(objective.getDisplayName().getString()));
        scoreboard.listPlayerScores(objective).stream()
                .filter(entry -> !entry.isHidden())
                .sorted(DISPLAY_ORDER)
                .limit(MAX_VISIBLE_ENTRIES)
                .map(entry -> row(scoreboard.getPlayersTeam(entry.owner()), entry, quest))
                .map(SidebarScoreboardReader::plain)
                .filter(line -> !line.isEmpty())
                .forEach(lines::add);
        return List.copyOf(lines);
    }

    private static String row(PlayerTeam team, PlayerScoreEntry entry, boolean quest) {
        // Hypixel splits text across the prefix and suffix of a synthetic score holder.
        // Keep the normal projection for weather icons, explicit displays and teamless scores.
        if (quest && team != null && entry.display() == null) {
            String joined = team.getPlayerPrefix().getString() + team.getPlayerSuffix().getString();
            if (!plain(joined).isEmpty()) return joined;
        }
        return PlayerTeam.formatNameForTeam(team, entry.ownerName()).getString();
    }

    private static Objective displayedObjective(Scoreboard scoreboard, String localScoreboardName) {
        if (scoreboard == null) return null;
        PlayerTeam team = localScoreboardName == null ? null
                : scoreboard.getPlayersTeam(localScoreboardName);
        DisplaySlot slot = team == null ? null : MinecraftClientCompat.teamSidebarSlot(team);
        if (slot != null) {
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
