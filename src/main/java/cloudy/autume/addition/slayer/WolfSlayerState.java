package cloudy.autume.addition.slayer;

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

import static cloudy.autume.addition.slayer.WolfSlayerEvidence.*;

/** Main-thread encounter lifecycle. Do not reattach stale or completed encounters. */
final class WolfSlayerState {
    static final long TTL = TimeUnit.SECONDS.toNanos(2);
    // The belt's egg animation outlasts the ordinary 2 s sidebar freshness.
    // This is an expiry, never a delay before accepting a fresh personal pair.
    static final long COCOON_WINDOW = TimeUnit.SECONDS.toNanos(15);
    static final Snapshot IDLE = new Snapshot(null, Phase.UNKNOWN, null, null, Confidence.UNKNOWN, 0);

    record Snapshot(Quest quest, Phase phase, Progress progress, Boss boss, Confidence confidence,
                    long updatedAt) {
        boolean visible() { return quest != null && confidence == Confidence.CONFIRMED; }
    }

    private Snapshot state = IDLE;
    private Quest ended;
    // Retain identity only to reject the previous mob. The old pair cannot
    // establish ownership of a respawn, even if its tags are still visible.
    private record Previous(Quest quest, UUID label, UUID body, long seenAt) {}
    private Previous previous;

    boolean waitingForCocoon() {
        return state.phase() == Phase.COCOONED;
    }

    Snapshot observe(Sidebar sidebar, Boss resolved, long now) {
        return observe(sidebar, resolved, null, now, id -> false);
    }

    private boolean freshRespawn(Boss resolved, UUID body, Predicate<UUID> removed) {
        if (resolved == null || body == null || body.equals(previous.body())) return false;
        // A stand can be reused. In that case require positive removal of the old
        // body as well as the ordinary owner, title and unique visible body checks.
        return !previous.label().equals(resolved.labelId())
                || previous.body() != null && removed.test(previous.body());
    }

    Snapshot observe(Sidebar sidebar, Boss resolved, UUID body, long now, Predicate<UUID> removed) {
        expireCocoon(now);
        boolean fighting = sidebar != null
                && (sidebar.phase() == Phase.BOSS_DETECTED || sidebar.phase() == Phase.QUEST_ACTIVE);
        if (waitingForCocoon()) {
            // COMPLETE, a blank sidebar and STARTED may arrive in any order.
            // Only the same tier can resume. Ordinary spawning starts its own quest.
            if (sidebar == null) return state;
            if (sidebar.quest().equals(state.quest()) && sidebar.phase() != Phase.SPAWNING
                    && (!fighting || !freshRespawn(resolved, body, removed))) return state;
            reset();
        }
        if (sidebar == null) {
            if (state.visible()) {
                state = new Snapshot(state.quest(), Phase.UNKNOWN, null, null, Confidence.STALE, now);
            }
            // A transient missing/blank sidebar is not permission to reattach a terminated boss.
            return state;
        }
        if (previous != null && (!previous.quest().equals(sidebar.quest()) || sidebar.phase() == Phase.SPAWNING)) {
            previous = null;
        }
        if (ended != null) {
            if (ended.equals(sidebar.quest()) && sidebar.phase() != Phase.SPAWNING) return state;
            ended = null;
            state = IDLE;
        }
        if (sidebar.phase() == Phase.COMPLETED) {
            end(Phase.COMPLETED, now, sidebar.quest());
            return state;
        }
        Boss boss = fighting ? resolved : null;
        if (boss != null) {
            UUID known = body == null && previous != null ? previous.body() : body;
            previous = new Previous(sidebar.quest(), boss.labelId(), known, now);
        }
        state = new Snapshot(sidebar.quest(), boss == null ? sidebar.phase() : Phase.BOSS_ACTIVE,
                sidebar.progress(), boss, Confidence.CONFIRMED, now);
        return state;
    }

    boolean onPublicGame(String line, long now) {
        expireCocoon(now);
        switch (line) {
            case "YOU COCOONED YOUR SLAYER BOSS", "YOU COCOONED YOUR SLAYER BOSS!" -> {
                if (waitingForCocoon() || previous == null || !recent(previous.seenAt(), now)) return false;
                ended = null;
                state = new Snapshot(previous.quest(), Phase.COCOONED, null, null, Confidence.UNKNOWN, now);
            }
            case "SLAYER QUEST STARTED!" -> {
                if (waitingForCocoon()) return false;
                // Auto-Slayer can announce the restart before the cocoon line.
                state = IDLE;
                ended = null;
            }
            case "SLAYER QUEST FAILED!", "Your Slayer Quest has been cancelled!" -> endCurrent(Phase.FAILED, now);
            case "NICE! SLAYER BOSS SLAIN!", "SLAYER QUEST COMPLETE!" -> {
                if (waitingForCocoon()) return false;
                endCurrent(Phase.COMPLETED, now);
            }
            default -> { return false; }
        }
        return true;
    }

    void endCurrent(Phase phase, long now) {
        if (phase == Phase.FAILED) previous = null;
        if (state.quest() != null) end(phase, now, state.quest());
    }

    void invalidateCocoon(long now) {
        previous = null;
        if (waitingForCocoon()) end(Phase.COMPLETED, now, state.quest());
    }

    private void expireCocoon(long now) {
        if (waitingForCocoon() && !recent(state.updatedAt(), now)) invalidateCocoon(now);
    }

    private static boolean recent(long since, long now) {
        return now - since >= 0 && now - since <= COCOON_WINDOW;
    }

    private void end(Phase phase, long now, Quest quest) {
        if (Objects.equals(ended, quest)) return;
        ended = quest;
        state = new Snapshot(quest, phase, null, null, Confidence.UNKNOWN, now);
    }

    Snapshot snapshot(long now) {
        if (state.visible() && !fresh(state, now)) {
            return new Snapshot(state.quest(), Phase.UNKNOWN, null, null, Confidence.STALE, state.updatedAt());
        }
        return state;
    }

    private static boolean fresh(Snapshot value, long now) {
        return now - value.updatedAt() >= 0 && now - value.updatedAt() <= TTL;
    }

    void reset() {
        state = IDLE;
        ended = null;
        previous = null;
    }
}
