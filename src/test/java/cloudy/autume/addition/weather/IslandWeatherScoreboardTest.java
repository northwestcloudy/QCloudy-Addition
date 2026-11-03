package cloudy.autume.addition.weather;

import cloudy.autume.addition.tracker.IslandArea;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class IslandWeatherScoreboardTest {
    private static final String BREEZE = "\uE094";
    private static final String ASHFALL = "\uE091";
    private static final long START = 1_000_000_000L;

    @AfterEach
    void resetTracker() {
        IslandWeatherTracker.reset();
    }

    @Test
    void readsWeatherGlyphBesideTheClockWithoutAnEnglishWeatherLabel() {
        var parsed = scoreboard(IslandArea.DWARVEN_MINES, "7:30pm " + BREEZE);

        assertTrue(parsed.active());
        assertEquals("dwarven_mines.breeze", parsed.snapshot().weather().id());
        assertEquals(WeatherSnapshot.EvidenceSource.SCOREBOARD, parsed.snapshot().evidenceSource());
        assertFalse(parsed.snapshot().hasExplicitRemainingTime());
    }

    @Test
    void supportsAnExplicitStandaloneWeatherGlyph() {
        var parsed = scoreboard(IslandArea.CRIMSON_ISLE, ASHFALL);

        assertTrue(parsed.active());
        assertEquals("crimson_isle.ashfall", parsed.snapshot().weather().id());
    }

    @Test
    void preservesTheGlyphAcrossColorCodesAndNonBreakingSpaces() {
        var parsed = scoreboard(IslandArea.DWARVEN_MINES,
                "\u00a77 7:30pm\u00a0\u00a7b" + BREEZE + "\u00a7r");

        assertTrue(parsed.active());
        assertEquals("dwarven_mines.breeze", parsed.snapshot().weather().id());
    }

    @Test
    void resolvesSharedBreezeGlyphInsideEachSupportedIsland() {
        for (var entry : List.of(
                new IslandWeather(IslandArea.DWARVEN_MINES, "dwarven_mines.breeze"),
                new IslandWeather(IslandArea.CRYSTAL_HOLLOWS, "crystal_hollows.breeze"),
                new IslandWeather(IslandArea.GLACITE_TUNNELS, "glacite_tunnels.breeze"),
                new IslandWeather(IslandArea.JERRYS_WORKSHOP, "jerrys_workshop.breeze"))) {
            var parsed = scoreboard(entry.island(), "7:30pm " + BREEZE);
            assertTrue(parsed.active(), entry.island().name());
            assertEquals(entry.weatherId(), parsed.snapshot().weather().id());
        }
    }

    @Test
    void pinsEveryIslandMildAndExtremeGlyphToItsExpectedWeather() {
        var mild = IslandWeatherCatalog.Severity.MILD;
        var extreme = IslandWeatherCatalog.Severity.EXTREME;
        List<GlyphWeather> expected = List.of(
                new GlyphWeather(IslandArea.CRIMSON_ISLE, 0xE091, "crimson_isle.ashfall", "Ashfall", mild),
                new GlyphWeather(IslandArea.CRIMSON_ISLE, 0xE097, "crimson_isle.hellstorm", "Hellstorm", extreme),
                new GlyphWeather(IslandArea.SPIDERS_DEN, 0xE09A, "spiders_den.rain", "Rain", mild),
                new GlyphWeather(IslandArea.SPIDERS_DEN, 0xE100, "spiders_den.thunderstorm", "Thunderstorm", extreme),
                new GlyphWeather(IslandArea.MOONGLADE_MARSH, 0xE099, "moonglade_marsh.moonfall", "Moonfall", mild),
                new GlyphWeather(IslandArea.MOONGLADE_MARSH, 0xE100, "moonglade_marsh.fog", "Thunderstorm", extreme),
                new GlyphWeather(IslandArea.DWARVEN_MINES, 0xE094, "dwarven_mines.breeze", "Breeze", mild),
                new GlyphWeather(IslandArea.DWARVEN_MINES, 0xE098, "dwarven_mines.mist", "Mist", extreme),
                new GlyphWeather(IslandArea.CRYSTAL_HOLLOWS, 0xE094, "crystal_hollows.breeze", "Breeze", mild),
                new GlyphWeather(IslandArea.CRYSTAL_HOLLOWS, 0xE09C, "crystal_hollows.rockfall", "Rockfall", extreme),
                new GlyphWeather(IslandArea.GLACITE_TUNNELS, 0xE094, "glacite_tunnels.breeze", "Breeze", mild),
                new GlyphWeather(IslandArea.GLACITE_TUNNELS, 0xE09E, "glacite_tunnels.snowstorm", "Snowstorm", extreme),
                new GlyphWeather(IslandArea.THE_END, 0xE096, "the_end.wispful", "Wispfall", mild),
                new GlyphWeather(IslandArea.THE_END, 0xE095, "the_end.void_storm", "Voidstorm", extreme),
                new GlyphWeather(IslandArea.BACKWATER_BAYOU, 0xE09D, "backwater_bayou.smog", "Smog", mild),
                new GlyphWeather(IslandArea.BACKWATER_BAYOU, 0xE090, "backwater_bayou.acid_rain", "Acid Rain", extreme),
                new GlyphWeather(IslandArea.LOTUS_ATOLL, 0xE101, "lotus_atoll.tropical_rain", "Tropical Rain", mild),
                new GlyphWeather(IslandArea.LOTUS_ATOLL, 0xE093, "lotus_atoll.blossoming", "Blossoming", extreme),
                new GlyphWeather(IslandArea.GARDEN, 0xE09A, "garden.rain", "Rain", mild),
                new GlyphWeather(IslandArea.GARDEN, 0xE09B, "garden.blooming", "Blooming", extreme),
                new GlyphWeather(IslandArea.JERRYS_WORKSHOP, 0xE094, "jerrys_workshop.breeze", "Breeze", mild),
                new GlyphWeather(IslandArea.JERRYS_WORKSHOP, 0xE092, "jerrys_workshop.blizzard", "Blizzard", extreme));

        assertEquals(22, expected.size());
        for (var entry : expected) {
            var parsed = scoreboard(entry.island(), "7:30pm " + Character.toString(entry.glyph()));
            assertTrue(parsed.active(), entry.weatherId());
            var weather = parsed.snapshot().weather();
            assertEquals(entry.weatherId(), weather.id());
            assertEquals(entry.displayName(), weather.name());
            assertEquals(entry.severity(), weather.severity());
            assertFalse(parsed.snapshot().hasExplicitRemainingTime());
        }
    }

    @Test
    void oldFogGlyphRetainsFogWhileCurrentMarshThunderstormUsesItsReceivedName() {
        var oldFog = scoreboard(IslandArea.MOONGLADE_MARSH, "7:30pm \uE09F");
        var thunderstorm = scoreboard(IslandArea.MOONGLADE_MARSH, "7:30pm \uE100");

        assertTrue(oldFog.active());
        assertEquals("Fog", oldFog.snapshot().weather().name());
        assertTrue(thunderstorm.active());
        assertEquals("Thunderstorm", thunderstorm.snapshot().weather().name());
        assertEquals("moonglade_marsh.fog", oldFog.snapshot().weather().id());
        assertEquals(oldFog.snapshot().weather().id(), thunderstorm.snapshot().weather().id());
    }

    @Test
    void sharedThunderstormGlyphRetainsTheCurrentIslandsEffects() {
        var marsh = scoreboard(IslandArea.MOONGLADE_MARSH, "7:30pm \uE100").snapshot().weather();
        var spidersDen = scoreboard(IslandArea.SPIDERS_DEN, "7:30pm \uE100").snapshot().weather();

        assertTrue(marsh.effects().contains("Gain 10% more Forest Whispers"));
        assertFalse(spidersDen.effects().contains("Gain 10% more Forest Whispers"));
        assertTrue(spidersDen.effects().contains("Toxic Rain Slimes spawn around the island"));
        assertFalse(marsh.effects().contains("Toxic Rain Slimes spawn around the island"));
    }

    @Test
    void legacyEndWeatherTextNamesRemainAcceptedAlongsideCurrentNames() {
        for (String name : List.of("Wispful", "Wispfall")) {
            var parsed = IslandWeatherParser.parse(IslandArea.THE_END,
                    WeatherSnapshot.EvidenceSource.CHAT, List.of("Weather: " + name));
            assertTrue(parsed.active(), name);
            assertEquals("the_end.wispful", parsed.snapshot().weather().id());
        }
        for (String name : List.of("Void Storm", "Voidstorm")) {
            var parsed = IslandWeatherParser.parse(IslandArea.THE_END,
                    WeatherSnapshot.EvidenceSource.CHAT, List.of("Weather: " + name));
            assertTrue(parsed.active(), name);
            assertEquals("the_end.void_storm", parsed.snapshot().weather().id());
        }
    }

    @Test
    void repeatedSameWeatherGlyphDoesNotCreateAFalseConflict() {
        var parsed = IslandWeatherParser.parse(IslandArea.DWARVEN_MINES,
                WeatherSnapshot.EvidenceSource.SCOREBOARD,
                List.of("7:30pm " + BREEZE, BREEZE));

        assertTrue(parsed.active());
        assertEquals("dwarven_mines.breeze", parsed.snapshot().weather().id());
    }

    @Test
    void unrelatedWeatherDecorationDoesNotOverrideTheActualClockGlyph() {
        var parsed = IslandWeatherParser.parse(IslandArea.DWARVEN_MINES,
                WeatherSnapshot.EvidenceSource.SCOREBOARD,
                List.of("Guild: " + ASHFALL, "7:30pm " + BREEZE));

        assertTrue(parsed.active());
        assertEquals("dwarven_mines.breeze", parsed.snapshot().weather().id());
    }

    @Test
    void normalSunAndMoonClocksDoNotInventActiveWeather() {
        for (String clock : List.of("7:30am \u2600", "7:30pm \u263d", "7:30pm \u263e", "7:30pm")) {
            assertFalse(scoreboard(IslandArea.DWARVEN_MINES, clock).recognized(), clock);
        }
    }

    @Test
    void acceptsDayNightDecorationOnlyWhenAnActualWeatherGlyphIsAlsoPresent() {
        for (String clock : List.of("7:30am \u2600 " + BREEZE,
                "7:30pm \u263d " + BREEZE, BREEZE + " 7:30pm \u263e")) {
            assertTrue(scoreboard(IslandArea.DWARVEN_MINES, clock).active(), clock);
        }
    }

    @Test
    void unknownPrivateUseGlyphDoesNotInventWeather() {
        assertFalse(scoreboard(IslandArea.DWARVEN_MINES, "7:30pm \uE7FF").recognized());
    }

    @Test
    void bareWeatherGlyphInOtherInputSourcesIsNotScoreboardEvidence() {
        for (var source : WeatherSnapshot.EvidenceSource.values()) {
            if (source == WeatherSnapshot.EvidenceSource.SCOREBOARD) continue;
            assertFalse(IslandWeatherParser.parse(IslandArea.DWARVEN_MINES, source,
                    List.of("7:30pm " + BREEZE)).recognized(), source.name());
        }
    }

    @Test
    void rejectsKnownWeatherGlyphFromAnotherIsland() {
        assertFalse(scoreboard(IslandArea.DWARVEN_MINES, "7:30pm " + ASHFALL).recognized());
        assertFalse(scoreboard(IslandArea.CRIMSON_ISLE, "7:30pm " + BREEZE).recognized());
    }

    @Test
    void unsupportedIslandsAndMineshaftsCannotAcquireWeatherFromAGlyph() {
        for (var island : List.of(IslandArea.NONE, IslandArea.MINESHAFT,
                IslandArea.TORRHUS_CANYON, IslandArea.GALATEA, IslandArea.CRITTER_SAFARI)) {
            assertFalse(scoreboard(island, "7:30pm " + BREEZE).recognized(), island.name());
        }
    }

    @Test
    void refusesConflictingWeatherGlyphsEvenWhenOnlyOneBelongsToTheIsland() {
        assertFalse(scoreboard(IslandArea.DWARVEN_MINES,
                "7:30pm " + BREEZE + ASHFALL).recognized());
    }

    @Test
    void refusesConflictingClockRowsInsteadOfTakingTheFirst() {
        var parsed = IslandWeatherParser.parse(IslandArea.DWARVEN_MINES,
                WeatherSnapshot.EvidenceSource.SCOREBOARD,
                List.of("7:30pm " + BREEZE, "7:30pm " + ASHFALL));

        assertFalse(parsed.recognized());
    }

    @Test
    void weatherGlyphInUnrelatedTextIsNotAnActiveWeatherObservation() {
        for (String unrelated : List.of("Player " + BREEZE, "Guild: " + BREEZE,
                "Next Event " + BREEZE, "88:99pm " + BREEZE,
                "Player 7:30pm " + BREEZE, "7:30pm " + BREEZE + " Next Event")) {
            assertFalse(scoreboard(IslandArea.DWARVEN_MINES, unrelated).recognized(), unrelated);
        }
    }

    @Test
    void unknownGlyphBesideAKnownWeatherGlyphDoesNotEstablishAnUnambiguousClock() {
        assertFalse(scoreboard(IslandArea.DWARVEN_MINES,
                "7:30pm " + BREEZE + "\uE7FF").recognized());
    }

    @Test
    void aShortClockBlinkDoesNotImmediatelyHideAnObservedWeather() {
        observe(IslandArea.DWARVEN_MINES, "7:30pm " + BREEZE, START);
        assertFalse(observe(IslandArea.DWARVEN_MINES, "7:30pm \u263d", START + 1_000_000_000L));

        assertTrue(IslandWeatherTracker.current(START + 2_000_000_000L).isPresent());
    }

    @Test
    void lostScoreboardWeatherEvidenceExpiresInsteadOfStayingForever() {
        observe(IslandArea.DWARVEN_MINES, "7:30pm " + BREEZE, START);
        long expiry = START + IslandWeatherTracker.SCOREBOARD_EVIDENCE_TTL_NANOS;

        assertTrue(IslandWeatherTracker.current(expiry - 1L).isPresent());
        assertTrue(IslandWeatherTracker.current(expiry + 1L).isEmpty());
    }

    @Test
    void anotherActualGlyphObservationRefreshesTheEvidenceLifetime() {
        observe(IslandArea.DWARVEN_MINES, "7:30pm " + BREEZE, START);
        long seenAgain = START + 10_000_000_000L;
        observe(IslandArea.DWARVEN_MINES, "7:40pm " + BREEZE, seenAgain);

        assertTrue(IslandWeatherTracker.current(
                START + IslandWeatherTracker.SCOREBOARD_EVIDENCE_TTL_NANOS + 1L).isPresent());
        assertTrue(IslandWeatherTracker.current(
                seenAgain + IslandWeatherTracker.SCOREBOARD_EVIDENCE_TTL_NANOS + 1L).isEmpty());
    }

    @Test
    void ordinaryClockAndEmptyRefreshesDoNotKeepOldWeatherAlive() {
        observe(IslandArea.DWARVEN_MINES, "7:30pm " + BREEZE, START);
        observe(IslandArea.DWARVEN_MINES, "7:40pm \u263d", START + 10_000_000_000L);
        IslandWeatherTracker.observe(IslandArea.DWARVEN_MINES,
                WeatherSnapshot.EvidenceSource.SCOREBOARD, List.of(), START + 14_000_000_000L);

        assertTrue(IslandWeatherTracker.current(
                START + IslandWeatherTracker.SCOREBOARD_EVIDENCE_TTL_NANOS + 1L).isEmpty());
    }

    @Test
    void unrelatedMessagesDoNotRefreshScoreboardEvidenceLifetime() {
        observe(IslandArea.DWARVEN_MINES, "7:30pm " + BREEZE, START);
        IslandWeatherTracker.observe(IslandArea.DWARVEN_MINES,
                WeatherSnapshot.EvidenceSource.CHAT, List.of("Hello"), START + 14_000_000_000L);

        assertTrue(IslandWeatherTracker.current(
                START + IslandWeatherTracker.SCOREBOARD_EVIDENCE_TTL_NANOS + 1L).isEmpty());
    }

    @Test
    void conflictingWeatherInputDoesNotRefreshTheOldWeatherDeadline() {
        observe(IslandArea.DWARVEN_MINES, "7:30pm " + BREEZE, START);
        assertFalse(observe(IslandArea.DWARVEN_MINES,
                "7:40pm " + BREEZE + ASHFALL, START + 14_000_000_000L));

        assertTrue(IslandWeatherTracker.current(
                START + IslandWeatherTracker.SCOREBOARD_EVIDENCE_TTL_NANOS + 1L).isEmpty());
    }

    @Test
    void explicitWeatherEndStillClearsImmediatelyDuringTheBlinkGracePeriod() {
        observe(IslandArea.DWARVEN_MINES, "7:30pm " + BREEZE, START);
        assertTrue(IslandWeatherTracker.observe(IslandArea.DWARVEN_MINES,
                WeatherSnapshot.EvidenceSource.CHAT, List.of("Weather has ended."), START + 1L));

        assertTrue(IslandWeatherTracker.current(START + 2L).isEmpty());
    }

    @Test
    void islandChangeInvalidatesPreviousWeatherEvenForASharedGlyph() {
        observe(IslandArea.DWARVEN_MINES, "7:30pm " + BREEZE, START);
        IslandWeatherTracker.onIslandChanged(IslandArea.CRYSTAL_HOLLOWS);

        assertTrue(IslandWeatherTracker.current(START + 1L).isEmpty());
        observe(IslandArea.CRYSTAL_HOLLOWS, "7:30pm " + BREEZE, START + 2L);
        assertEquals("crystal_hollows.breeze",
                IslandWeatherTracker.current(START + 3L).orElseThrow().weather().id());
    }

    @Test
    void enteringAnUnsupportedIslandClearsTheCurrentWeatherImmediately() {
        observe(IslandArea.DWARVEN_MINES, "7:30pm " + BREEZE, START);
        IslandWeatherTracker.onIslandChanged(IslandArea.MINESHAFT);

        assertTrue(IslandWeatherTracker.current(START + 1L).isEmpty());
    }

    @Test
    void worldResetCannotRetainWeatherOrItsRefreshDeadline() {
        observe(IslandArea.DWARVEN_MINES, "7:30pm " + BREEZE, START);
        IslandWeatherTracker.reset();
        IslandWeatherTracker.onIslandChanged(IslandArea.DWARVEN_MINES);

        assertTrue(IslandWeatherTracker.current(START + 1L).isEmpty());
    }

    private static IslandWeatherParser.ParseResult scoreboard(IslandArea island, String line) {
        return IslandWeatherParser.parse(island, WeatherSnapshot.EvidenceSource.SCOREBOARD, List.of(line));
    }

    private static boolean observe(IslandArea island, String line, long nowNanos) {
        return IslandWeatherTracker.observe(island, WeatherSnapshot.EvidenceSource.SCOREBOARD,
                List.of(line), nowNanos);
    }

    private record IslandWeather(IslandArea island, String weatherId) {
    }

    private record GlyphWeather(IslandArea island, int glyph, String weatherId, String displayName,
                                IslandWeatherCatalog.Severity severity) {
    }
}
