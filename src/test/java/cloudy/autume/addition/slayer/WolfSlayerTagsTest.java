package cloudy.autume.addition.slayer;

import org.junit.jupiter.api.Test;

import java.util.List;

import static cloudy.autume.addition.slayer.WolfSlayerEvidence.*;
import static org.junit.jupiter.api.Assertions.*;

final class WolfSlayerTagsTest {
    @Test
    void mainNamesAndHealthAreNeverSummonsEvenAtZeroHealth() {
        for (String tier : List.of("I", "II", "III", "IV", "V", "Tier 5", "1")) {
            for (String name : List.of("Sven Packmaster", "Packmaster Sven", "Packmaster Soul")) {
                String title = "§c[Lv. 487] ♧ ☠ " + name + " " + tier;
                assertEquals(Tag.BODY, tag(title), title);
                assertEquals(Tag.BODY, tag(title + " 0/60M❤"), title);
            }
        }
        assertEquals(Tag.BODY, tag("§cPackmaster Soul 22.7M/60M❤"));
        assertEquals(Tag.BODY, tag("Sven Packmaster"));
        assertNull(bossLabel("Packmaster Soul 0/60M❤"));
        assertNull(bossLabel("Packmaster Sven IV"));
    }

    @Test
    void recognizesSummonsIndependentlyOfSolverEligibility() {
        for (String name : List.of("Warrior Wolf", "Ranger Wolf", "Howling Wolf", "Explosive Wolf",
                "Sven Pup", "Alpha Pup", "Alpha Chief")) {
            assertEquals(Tag.SUMMON, tag(name));
            assertEquals(Tag.SUMMON, tag("§c[Lv356] ♧ ☠ " + name + " 8M/8M❤"));
            assertEquals(Tag.SUMMON, tag("\uE001" + name + " 0/8M♥"));
            assertEquals(Tag.SUMMON, tag(name + " Stunned (2s)"));
            assertEquals(Tag.SUMMON, tag(name + " 1,000❤ VULNERABLE"));
        }
        assertNull(SvenP2Solver.chief("Warrior Wolf Stunned (2s)"));
        assertNull(SvenP2Solver.chief("Ranger Wolf 0/8M❤"));
    }

    @Test
    void onlyCompleteNamesAndOwnerRowsCount() {
        for (String line : List.of("Pet's Ranger Wolf", "Sven Pup Collection", "Explosive Wolfhound",
                "[NPC] Warrior Wolf", "[Lv50] Wolf 1M❤", "Wolf Pet", "Vulnerable", "Alpha Chief Pet",
                "Sven Packmaster Plushie", "SLAYER BOSS", "NICE! SLAYER BOSS SLAIN!", "Hi User's SLAYER BOSS")) {
            assertEquals(Tag.OTHER, tag(line), line);
        }
        assertEquals(Tag.OWNER, tag("§c☠ TestPlayer’s SLAYER BOSS ✦"));
        assertEquals(Tag.OWNER, tag("Names' SLAYER BOSS"));
        assertEquals(Tag.OTHER_BOSS, tag("[Lv150] ☠ Revenant Horror IV 1M❤"));
        assertEquals(Tag.OTHER_BOSS, tag("Voidgloom Seraph 1.2M❤"));
    }
}
