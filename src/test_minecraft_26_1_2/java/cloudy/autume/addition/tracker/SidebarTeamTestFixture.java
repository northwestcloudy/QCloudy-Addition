package cloudy.autume.addition.tracker;

import net.minecraft.ChatFormatting;
import net.minecraft.world.scores.PlayerTeam;

final class SidebarTeamTestFixture {
    private SidebarTeamTestFixture() {
    }

    static void setRed(PlayerTeam team) {
        team.setColor(ChatFormatting.RED);
    }
}
