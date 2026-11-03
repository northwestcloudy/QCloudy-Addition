package cloudy.autume.addition.weather;

import cloudy.autume.addition.tracker.IslandArea;

import java.util.Optional;

/** Session-only current-island weather state. */
public final class IslandWeatherTracker {
    // This is a freshness bound on received evidence, not a weather schedule.
    // It bridges the server's alternating clock/weather sidebar display.
    static final long SCOREBOARD_EVIDENCE_TTL_NANOS = 15_000_000_000L;
    private static IslandArea currentIsland = IslandArea.NONE;
    private static WeatherSnapshot current;
    private static long scoreboardObservedAtNanos;

    private IslandWeatherTracker() {
    }

    /**
     * Applies one explicit received-text observation. Unrecognized or
     * cross-island text cannot overwrite a previously proven snapshot.
     */
    public static boolean observe(IslandArea island,
                                  WeatherSnapshot.EvidenceSource source,
                                  Iterable<String> receivedTexts) {
        return observe(island, source, receivedTexts, System.nanoTime());
    }

    static boolean observe(IslandArea island,
                           WeatherSnapshot.EvidenceSource source,
                           Iterable<String> receivedTexts,
                           long nowNanos) {
        onIslandChanged(island);
        IslandWeatherParser.ParseResult parsed =
                IslandWeatherParser.parse(currentIsland, source, receivedTexts);
        if (!parsed.recognized()) return false;
        current = parsed.snapshot();
        scoreboardObservedAtNanos = nowNanos;
        return true;
    }

    public static Optional<WeatherSnapshot> current() {
        return current(System.nanoTime());
    }

    static Optional<WeatherSnapshot> current(long nowNanos) {
        if (current == null || current.island() != currentIsland) return Optional.empty();
        if (current.evidenceSource() == WeatherSnapshot.EvidenceSource.SCOREBOARD
                && nowNanos - scoreboardObservedAtNanos >= SCOREBOARD_EVIDENCE_TTL_NANOS) {
            clear();
            return Optional.empty();
        }
        return Optional.of(current);
    }

    /** Immediately rejects state retained from a different world or island. */
    public static void onIslandChanged(IslandArea island) {
        IslandArea next = island == null ? IslandArea.NONE : island;
        if (next != currentIsland) clear();
        currentIsland = next;
        if (!currentIsland.isWeatherIsland()) clear();
    }

    public static void clear() {
        current = null;
        scoreboardObservedAtNanos = 0L;
    }

    public static void reset() {
        currentIsland = IslandArea.NONE;
        clear();
    }
}
