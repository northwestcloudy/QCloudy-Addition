package cloudy.autume.addition.slayer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Locale;

/** No original chat, player names, UUIDs, addresses or coordinates enter this buffer. */
final class WolfSlayerDiagnostics {
    static final int LIMIT = 256;
    private static final long MAX_AGE = TimeUnit.MINUTES.toNanos(20);
    private static final long REPEAT_INTERVAL = TimeUnit.SECONDS.toNanos(2);
    private static final Pattern CANDIDATE = Pattern.compile(
            "\\b(bloodfrenzy|ferocious charge|howl|polterage|spectre rush|vulnerable|invulnerable|wolf repellent|beast swipe)\\b",
            Pattern.CASE_INSENSITIVE);
    private final ArrayDeque<Entry> entries = new ArrayDeque<>(LIMIT);
    private final EnumMap<Signal, Long> actionBar = new EnumMap<>(Signal.class);
    private final EnumMap<Signal, Long> system = new EnumMap<>(Signal.class);
    private boolean enabled;
    private long started;
    private long tick;
    private String lastPossession = "";

    enum Signal {
        BLOODFRENZY, HOWL, CHARGE, POLTERAGE, SPECTRE_RUSH, VULNERABLE, INVULNERABLE, REPELLENT, BEAST_SWIPE,
        DISCONNECT, WORLD, CONTEXT, DEATH
    }

    private record Entry(long elapsed, long tick, String data) {}

    void start(long now) {
        entries.clear();
        actionBar.clear();
        system.clear();
        enabled = true;
        started = now;
        tick = 0;
        lastPossession = "";
    }

    void stop() {
        enabled = false;
    }

    void tick() {
        if (enabled) tick++;
    }

    boolean active(long now) {
        if (enabled && now - started >= MAX_AGE) stop();
        return enabled;
    }

    void event(Signal signal, long now) {
        append(now, signal.name());
    }

    void observePublicText(String text, boolean overlay, long now) {
        if (!active(now)) return;
        Matcher matcher = CANDIDATE.matcher(text);
        while (matcher.find()) {
            Signal sign = switch (matcher.group(1).toLowerCase(Locale.ROOT)) {
                case "bloodfrenzy" -> Signal.BLOODFRENZY;
                case "ferocious charge" -> Signal.CHARGE;
                case "howl" -> Signal.HOWL;
                case "polterage" -> Signal.POLTERAGE;
                case "spectre rush" -> Signal.SPECTRE_RUSH;
                case "vulnerable" -> Signal.VULNERABLE;
                case "invulnerable" -> Signal.INVULNERABLE;
                case "wolf repellent" -> Signal.REPELLENT;
                case "beast swipe" -> Signal.BEAST_SWIPE;
                default -> throw new IllegalStateException("Unknown Wolf Slayer diagnostic candidate");
            };
            candidate(overlay, sign, now);
        }
    }

    private void candidate(boolean overlay, Signal sign, long now) {
        if (!active(now)) return;
        var seen = overlay ? actionBar : system;
        Long last = seen.get(sign);
        if (last != null && now - last < REPEAT_INTERVAL) return;
        seen.put(sign, now);
        append(now, (overlay ? "ACTION_BAR" : "SYSTEM") + " candidate=" + sign.name());
    }

    void observe(WolfSlayerState.Snapshot state, boolean alphaHost, WolfSlayerEvidence.Source source, long now) {
        if (!active(now) || state.quest() == null) return;
        var p = state.progress();
        append(now, source + " " + (alphaHost ? "alpha-host" : "other-hypixel-host")
                + " tier=" + state.quest().tier() + " variant=" + state.quest().variant()
                + " phase=" + state.phase() + " confidence=" + state.confidence()
                + " owner=" + (state.boss() == null ? "UNKNOWN" : "PUBLIC_LABEL")
                + (p == null ? "" : " progress=" + Math.round(p.ratio() * 1000) + "/1000:" + p.confidence()));
    }

    void possession(String details, long now) {
        if (details.equals(lastPossession)) return;
        lastPossession = details;
        append(now, details.startsWith("P1_") ? details : "P2 " + details);
    }

    void readiness(WolfSlayerClient.Health health, long now) {
        append(now, "CHECK stage=" + health.stage() + " context=" + health.context()
                + " source=" + health.source());
    }

    private void append(long now, String data) {
        if (!active(now) || now < started) return;
        long elapsed = now - started;
        Entry last = entries.peekLast();
        if (last != null && last.data().equals(data) && elapsed - last.elapsed() < REPEAT_INTERVAL) return;
        if (entries.size() == LIMIT) entries.removeFirst();
        entries.addLast(new Entry(elapsed, tick, data));
    }

    List<String> lines() {
        var result = new ArrayList<String>(entries.size() + 1);
        result.add("QCA Wolf Slayer diagnostic v1 | local | no original chat or entity identifiers");
        for (Entry entry : entries) {
            result.add("+" + TimeUnit.NANOSECONDS.toMillis(entry.elapsed()) + "ms tick=" + entry.tick()
                    + " " + entry.data());
        }
        return List.copyOf(result);
    }

    Path export(Path folder) throws IOException {
        Files.createDirectories(folder);
        Path file = Files.createTempFile(folder, "wolf-slayer-", ".log");
        Files.write(file, lines(), StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);
        return file;
    }

    void clear() {
        stop();
        entries.clear();
    }
}
