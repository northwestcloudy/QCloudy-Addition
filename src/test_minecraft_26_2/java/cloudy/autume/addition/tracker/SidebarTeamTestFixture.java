package cloudy.autume.addition.tracker;

import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.TeamColor;

import java.util.Optional;

final class SidebarTeamTestFixture {
    private SidebarTeamTestFixture() {
    }

    static void setRed(PlayerTeam team) {
        team.setColor(Optional.of(TeamColor.RED));
    }
}
