package cloudy.autume.addition.tracker;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.ScoreAccess;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

final class SidebarScoreboardReaderTest {
    @Test
    void retainsTheOwnerGlyphBetweenTeamPrefixAndSuffix() {
        Scoreboard scoreboard = new Scoreboard();
        Objective objective = objective(scoreboard, "sidebar", "§eSKYBLOCK");
        scoreboard.setDisplayObjective(DisplaySlot.SIDEBAR, objective);
        String glyph = "\uE094";
        score(scoreboard, objective, glyph, 1);
        PlayerTeam team = scoreboard.addPlayerTeam("weather");
        team.setPlayerPrefix(Component.literal("§7 12:34 §f"));
        team.setPlayerSuffix(Component.literal(" §8"));
        scoreboard.addPlayerToTeam(glyph, team);

        assertEquals(List.of("SKYBLOCK", "12:34 " + glyph),
                SidebarScoreboardReader.read(scoreboard, "local"));
    }

    @Test
    void usesModernDisplayNameWithoutLeakingItsHiddenOwnerIdentifier() {
        Scoreboard scoreboard = new Scoreboard();
        Objective objective = objective(scoreboard, "sidebar", "SKYBLOCK");
        scoreboard.setDisplayObjective(DisplaySlot.SIDEBAR, objective);
        score(scoreboard, objective, "internalId", 1)
                .display(Component.literal("§f\uE094"));
        PlayerTeam team = scoreboard.addPlayerTeam("decorations");
        team.setPlayerPrefix(Component.literal("12:34 "));
        team.setPlayerSuffix(Component.literal(" "));
        scoreboard.addPlayerToTeam("internalId", team);

        assertEquals(List.of("SKYBLOCK", "12:34 \uE094"),
                SidebarScoreboardReader.read(scoreboard, "local"));
    }

    @Test
    void readsTeamlessNamesInVanillaScoreAndCaseInsensitiveTieOrder() {
        Scoreboard scoreboard = new Scoreboard();
        Objective objective = objective(scoreboard, "sidebar", "SKYBLOCK");
        scoreboard.setDisplayObjective(DisplaySlot.SIDEBAR, objective);
        score(scoreboard, objective, "bottom", 1);
        score(scoreboard, objective, "Beta", 2);
        score(scoreboard, objective, "alpha", 2);
        score(scoreboard, objective, "Profile: Apple", 3);

        assertEquals(List.of("SKYBLOCK", "Profile: Apple", "alpha", "Beta", "bottom"),
                SidebarScoreboardReader.read(scoreboard, "local"));
    }

    @Test
    void excludesHiddenScoresAndRowsBeyondTheFifteenVisibleEntries() {
        Scoreboard scoreboard = new Scoreboard();
        Objective objective = objective(scoreboard, "sidebar", "SKYBLOCK");
        scoreboard.setDisplayObjective(DisplaySlot.SIDEBAR, objective);
        score(scoreboard, objective, "#hidden", 100);
        IntStream.range(0, 16).forEach(index ->
                score(scoreboard, objective, "line" + index, 16 - index));

        List<String> expected = new ArrayList<>(List.of("SKYBLOCK"));
        IntStream.range(0, 15).mapToObj(index -> "line" + index).forEach(expected::add);
        assertEquals(expected, SidebarScoreboardReader.read(scoreboard, "local"));
    }

    @Test
    void prefersTheLocalTeamsColoredSidebarAndFallsBackWhenItIsAbsent() {
        Scoreboard scoreboard = new Scoreboard();
        Objective shared = objective(scoreboard, "shared", "Shared");
        scoreboard.setDisplayObjective(DisplaySlot.SIDEBAR, shared);
        PlayerTeam local = scoreboard.addPlayerTeam("localTeam");
        local.setColor(ChatFormatting.RED);
        scoreboard.addPlayerToTeam("local", local);
        assertEquals(List.of("Shared"), SidebarScoreboardReader.read(scoreboard, "local"));

        Objective colored = objective(scoreboard, "colored", "Actual Sidebar");
        scoreboard.setDisplayObjective(DisplaySlot.TEAM_RED, colored);
        score(scoreboard, colored, "\uE094", 1);
        score(scoreboard, shared, "not visible", 1);
        assertEquals(List.of("Actual Sidebar", "\uE094"),
                SidebarScoreboardReader.read(scoreboard, "local"));
    }

    @Test
    void returnsNoEvidenceWithoutADisplayedSidebar() {
        Scoreboard scoreboard = new Scoreboard();
        Objective unused = objective(scoreboard, "unused", "Unused");
        score(scoreboard, unused, "\uE094", 1);
        assertEquals(List.of(), SidebarScoreboardReader.read(scoreboard, "local"));
    }

    private static Objective objective(Scoreboard scoreboard, String name, String title) {
        return scoreboard.addObjective(name, ObjectiveCriteria.DUMMY, Component.literal(title),
                ObjectiveCriteria.RenderType.INTEGER, false, null);
    }

    private static ScoreAccess score(Scoreboard scoreboard, Objective objective, String owner, int value) {
        ScoreAccess score = scoreboard.getOrCreatePlayerScore(ScoreHolder.forNameOnly(owner), objective);
        score.set(value);
        return score;
    }
}
