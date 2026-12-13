package cloudy.autume.addition.slayer;

import cloudy.autume.addition.config.ModConfig;
import com.google.gson.Gson;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static cloudy.autume.addition.slayer.WolfSlayerEvidence.*;
import static org.junit.jupiter.api.Assertions.*;

/** Artificial fixtures using public Slayer grammar. None are Alpha gameplay captures. */
class WolfSlayerTest {
    private static List<String> lines(String name, String detail) {
        return List.of("SKYBLOCK", "⏣ Howling Cave", "Slayer Quest", name, detail, "www.hypixel.net");
    }

    private static Sidebar spawn() {
        return sidebar(lines("Sven Packmaster IV", "(1.2k/4.8k) Combat XP"));
    }

    private static Sidebar fight() {
        return sidebar(lines("Sven Packmaster IV", "Slay the boss!"));
    }

    @Test
    void allFourSvenTiersDoNotAssumeRulesetFromName() {
        for (var tier : List.of("I", "II", "III", "IV")) {
            var q = sidebar(lines("§aSven Packmaster " + tier, "47.25%"));
            assertEquals(tier, q.quest().tier());
            assertEquals(Variant.SVEN_RULES_UNKNOWN, q.quest().variant());
            assertEquals(Phase.SPAWNING, q.phase());
            assertFalse(q.progress().goal() > 0);
            assertEquals(.4725, q.progress().ratio(), 1e-9);
        }
    }

    @Test
    void tierFiveUsesExplicitSoulNameAndNoLegacyAssumptions() {
        for (String name : List.of("Packmaster Soul", "Packmaster Soul V", "Sven Packmaster V", "Sven Packmaster Tier 5")) {
            var q = sidebar(lines(name, "Slay the boss!"));
            assertEquals("V", q.quest().tier());
            assertEquals(Variant.PACKMASTER_SOUL, q.quest().variant());
            assertNull(q.progress());
        }
        assertNull(sidebar(lines("Packmaster Soul IV", "Slay the boss!")));
        assertEquals("Packmaster Soul", sidebar(lines("Sven Packmaster V", "Slay the boss!")).quest().name());
    }

    @Test
    void exactAndAbbreviatedXpKeepSeparateConfidence() {
        var exact = sidebar(lines("Sven Packmaster II", "(1,200/4,800) Combat XP")).progress();
        assertEquals(1200, exact.current());
        assertEquals(4800, exact.goal());
        assertEquals(Confidence.CONFIRMED, exact.confidence());
        assertEquals(Confidence.ESTIMATED, spawn().progress().confidence());
        assertEquals(.25, spawn().progress().ratio());
        var fractional = sidebar(lines("Sven Packmaster II", "(0.5/4.8k) Combat XP")).progress();
        assertEquals(.5, fractional.current());
        assertEquals(4800, fractional.goal());
    }

    @Test
    void malformedOrUnrelatedProgressDoesNotInventXp() {
        for (String row : List.of("(3/2) Combat XP", "101%", "(1/0) Combat XP",
                "(2/5 Kills", "my 60%", "(2/5) Kills", "1,00/450 Combat XP", "2/5) Combat XP")) {
            assertNull(sidebar(lines("Sven Packmaster IV", row)).progress(), row);
        }
        assertNull(sidebar(lines("Voidgloom Seraph IV", "Slay the boss!")));
        assertNull(sidebar(List.of("Sven Packmaster IV", "Slay the boss!")));
        assertNull(sidebar(List.of("Slayer Quest", "Slayer Quest", "Sven Packmaster III", "Slay the boss!")));
    }

    @Test
    void publicHealthIsLiteralDoesNotInventCapAndZeroIsRejected() {
        assertEquals(new BossLabel("Sven Packmaster", "III", "22.7k", null),
                bossLabel("§7[Lv240] §cSven Packmaster III 22.7k❤"));
        assertEquals("12M", bossLabel("Packmaster Soul V 4M/12M❤").max());
        assertNull(bossLabel("Sven Packmaster IV 0.0k❤"));
        assertNull(bossLabel("Sven Packmaster IV INVULNERABLE"));
        assertNull(bossLabel("Packmaster Soul V 12M/4M❤"));
    }

    private static Mark label(UUID id, double x, String text, boolean visible) {
        return new Mark(id, x, .29, 0, null, bossLabel(text), visible);
    }

    private static Mark tag(double x, String text, boolean visible) {
        return new Mark(UUID.randomUUID(), x, .55, 0, owner(text), null, visible);
    }

    @Test
    void ownershipRequiresMatchingVisibleStackAndExactUsername() {
        var own = tag(0.01, "TestPlayer's SLAYER BOSS", true);
        var other = tag(8, "TestPlayer2's SLAYER BOSS", true);
        var ownBoss = label(UUID.randomUUID(), 0, "Sven Packmaster IV 8k❤", true);
        var otherBoss = label(UUID.randomUUID(), 8, "Sven Packmaster IV 7k❤", true);
        Boss resolved = resolveBoss(fight().quest(), "TestPlayer", List.of(own, ownBoss, other, otherBoss));
        assertEquals(ownBoss.identity(), resolved.labelId());
        assertNull(resolveBoss(fight().quest(), "TestPlayer", List.of(other, otherBoss)));
        assertNull(resolveBoss(fight().quest(), "TestPlayer", List.of(own, otherBoss)));
        assertNull(owner("look! TestPlayer's SLAYER BOSS"));
        assertEquals("test", owner("test' SLAYER BOSS"));
        assertEquals("Names", owner("§bNames’  §cSLAYER BOSS"));
    }

    @Test
    void ambiguousInvisibleWrongTierOrDuplicatedMarksFailClosed() {
        var q = fight().quest();
        var id = UUID.randomUUID();
        var own = tag(0, "Self's SLAYER BOSS", true);
        var boss = label(id, 0, "Sven Packmaster IV 8k❤", true);
        assertNull(resolveBoss(q, "Self", List.of(own, boss, tag(.16, "Other's SLAYER BOSS", false))));
        var add = tag(2, "Self's SLAYER BOSS", true);
        assertEquals(id, resolveBoss(q, "Self", List.of(own, boss, add)).labelId());
        assertNull(resolveBoss(q, "Self", List.of(own, boss, add,
                label(UUID.randomUUID(), 2, "Sven Packmaster IV 7k❤", true))));
        assertNull(resolveBoss(q, "Self", List.of(own, boss, label(UUID.randomUUID(), .2, "Sven Packmaster IV 7k❤", true))));
        assertNull(resolveBoss(q, "Self", List.of(own, label(id, 0, "Sven Packmaster IV 8k❤", false))));
        assertNull(resolveBoss(q, "Self", List.of(own, label(id, 0, "Sven Packmaster II 8k❤", true))));
    }

    @Test
    void delayedLoadDetachAndUuidReplacementFollowTheCurrentPair() {
        var s = new WolfSlayerState();
        var a = new Boss(UUID.randomUUID(), UUID.randomUUID());
        var b = new Boss(UUID.randomUUID(), UUID.randomUUID());
        assertEquals(Phase.SPAWNING, s.observe(spawn(), null, 1).phase());
        assertEquals(Phase.BOSS_DETECTED, s.observe(fight(), null, 10).phase());
        assertEquals(Phase.BOSS_ACTIVE, s.observe(fight(), a, 20).phase());
        assertSame(a, s.observe(fight(), a, 30).boss());
        assertSame(b, s.observe(fight(), b, 40).boss());
        assertNull(s.observe(fight(), null, 50).boss());
        assertSame(b, s.observe(fight(), b, 60).boss());
        assertFalse(s.snapshot(61 + WolfSlayerState.TTL).visible());
        assertNull(s.snapshot(61 + WolfSlayerState.TTL).boss());
    }

    @Test
    void cancelCompletionDeathAndWorldResetClearEvidence() {
        for (String event : List.of("SLAYER QUEST FAILED!", "Your Slayer Quest has been cancelled!",
                "NICE! SLAYER BOSS SLAIN!", "SLAYER QUEST COMPLETE!")) {
            var s = new WolfSlayerState();
            var own = new Boss(UUID.randomUUID(), UUID.randomUUID());
            s.observe(fight(), own, 1);
            s.onPublicGame(event, 2);
            assertNull(s.observe(fight(), own, 3).boss());
            s.observe(null, null, 4);
            assertFalse(s.observe(fight(), own, 5).visible());
            s.onPublicGame("SLAYER QUEST STARTED!", 6);
            assertSame(own, s.observe(fight(), own, 7).boss());
            s.endCurrent(Phase.FAILED, 8);
            assertFalse(s.observe(fight(), own, 9).visible());
            s.reset();
            assertNull(s.snapshot(10).quest());
        }
    }

    @Test
    void emptySidebarBecomesStaleAndNoProgressAfterCompletion() {
        var s = new WolfSlayerState();
        s.observe(spawn(), null, 1);
        assertEquals(Confidence.STALE, s.observe(null, null, 2).confidence());
        assertNull(s.snapshot(2).progress());
        assertEquals(Phase.COMPLETED, s.observe(sidebar(lines("Sven Packmaster IV", "Boss slain!")), null, 3).phase());
        assertEquals(Phase.SPAWNING, s.observe(spawn(), null, 4).phase());
    }

    @Test
    void diagnosticsAreOffByDefaultBoundedDeduplicatedAndLocal(@TempDir Path temp) throws Exception {
        var d = new WolfSlayerDiagnostics();
        d.event(WolfSlayerDiagnostics.Signal.WORLD, 0);
        assertEquals(1, d.lines().size());
        d.start(0);
        d.observePublicText("Howl", true, 1);
        d.observePublicText("Howl", true, 2);
        assertEquals(2, d.lines().size());
        for (int i = 1; i <= 400; i++) {
            d.tick();
            d.event(WolfSlayerDiagnostics.Signal.WORLD, TimeUnit.SECONDS.toNanos(i * 2L));
        }
        assertEquals(WolfSlayerDiagnostics.LIMIT + 1, d.lines().size());
        Path log = d.export(temp);
        assertEquals(temp, log.getParent());
        assertEquals(d.lines(), Files.readAllLines(log));
        assertFalse(d.active(TimeUnit.MINUTES.toNanos(20)));
        d.clear();
        assertEquals(1, d.lines().size());
        assertTrue(Files.exists(log));
    }

    @Test
    void diagnosticCandidatesSeparateOppositeStatesAndDoNotRetainText() {
        var d = new WolfSlayerDiagnostics();
        d.start(0);
        d.observePublicText("Howling Cave", true, 1);
        assertEquals(1, d.lines().size());
        d.observePublicText("INVULNERABLE SamplePrivateToken", true, 2);
        assertEquals(2, d.lines().size());
        assertTrue(d.lines().getLast().endsWith("candidate=INVULNERABLE"));
        assertFalse(d.lines().getLast().contains("SamplePrivateToken"));
        d.observePublicText("VULNERABLE", true, 3);
        assertTrue(d.lines().getLast().endsWith("candidate=VULNERABLE"));
    }

    @Test
    void onlyTheLocalBossPairCountsAmongOwnersOnFourChiefs() {
        var q = sidebar(lines("Sven Packmaster V", "Slay the boss!")).quest();
        var name = label(UUID.randomUUID(), 0, "[Lv487] ♧ ☠ Packmaster Soul 28.4M/40M❤", true);
        var own = tag(0, "Names' SLAYER BOSS", true);
        var tags = List.of(tag(3, "Names' SLAYER BOSS", true), tag(5, "Names' SLAYER BOSS", true),
                tag(7, "Names' SLAYER BOSS", true), tag(9, "Names' SLAYER BOSS", true));
        var marks = new java.util.ArrayList<>(tags);
        marks.add(name);
        assertNull(resolveBoss(q, "Names", marks));
        marks.add(own);
        assertNull(resolveBoss(q, "Other", marks));
        assertNull(resolveBoss(q, "Name", marks));
        marks.add(tag(11, "Other's SLAYER BOSS", true));
        marks.add(label(UUID.randomUUID(), 11, "[Lv487] ☠ Packmaster Soul 31M/40M❤", true));
        var match = resolveBoss(q, "Names", marks);
        assertEquals(name.identity(), match.labelId());
        assertEquals(own.identity(), match.ownerId());
        assertTrue(eligibleChief("Names", marks, 3, .29, 0, true));
        assertFalse(eligibleChief("Names", marks, 11, .29, 0, false));
        assertFalse(eligibleChief("Names", marks, 13, .29, 0, true));
        marks.add(tag(0, "Other's SLAYER BOSS", true));
        assertNull(resolveBoss(q, "Names", marks));
    }

    @Test
    void oldConfigurationDropsHudKeysAndPreservesIndependentSettings() {
        var gson = new Gson();
        var config = gson.fromJson("""
                {"configVersion":32,"manualReconnectButton":false,"wolfSlayer":{"enabled":true,"spawnProgress":true,
                "bossStatus":true,"bossHighlight":true,"svenP2Solver":true},"hudStyle":{"wolfSlayerX":17}}
                """, ModConfig.class);
        config.normalize();
        assertFalse(config.manualReconnectButton);
        assertTrue(config.wolfSlayer.bossHighlight);
        assertTrue(config.wolfSlayer.svenP2Solver);
        var json = gson.toJsonTree(config).getAsJsonObject();
        assertEquals(java.util.Set.of("bossHighlight", "svenP2Solver"), json.getAsJsonObject("wolfSlayer").keySet());
        assertFalse(json.getAsJsonObject("hudStyle").has("wolfSlayerX"));
        config.wolfSlayer = null;
        config.normalize();
        assertFalse(config.wolfSlayer.anyHighlight());
    }
}
