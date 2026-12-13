package cloudy.autume.addition.slayer;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

import static cloudy.autume.addition.slayer.WolfSlayerEvidence.*;

/** Main-thread encounter lifecycle. Do not reattach stale or completed encounters. */
final class WolfSlayerState {
    static final long TTL = TimeUnit.SECONDS.toNanos(2);
    static final Snapshot IDLE = new Snapshot(null, Phase.UNKNOWN, null, null, Confidence.UNKNOWN, 0);

    record Snapshot(Quest quest, Phase phase, Progress progress, Boss boss, Confidence confidence,
                    long updatedAt) {
        boolean visible() { return quest != null && confidence == Confidence.CONFIRMED; }
    }

    private Snapshot state = IDLE;
    private Quest ended;

    Snapshot observe(Sidebar sidebar, Boss resolved, long now) {
        if (sidebar == null) {
            if (state.visible()) {
                state = new Snapshot(state.quest(), Phase.UNKNOWN, null, null, Confidence.STALE, now);
            }
            // A transient missing/blank sidebar is not permission to reattach a terminated boss.
            return state;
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
        Boss boss = sidebar.phase() == Phase.BOSS_DETECTED || sidebar.phase() == Phase.QUEST_ACTIVE ? resolved : null;
        state = new Snapshot(sidebar.quest(), boss == null ? sidebar.phase() : Phase.BOSS_ACTIVE,
                sidebar.progress(), boss, Confidence.CONFIRMED, now);
        return state;
    }

    boolean onPublicGame(String line, long now) {
        switch (line) {
            case "SLAYER QUEST STARTED!" -> reset();
            case "SLAYER QUEST FAILED!", "Your Slayer Quest has been cancelled!" -> endCurrent(Phase.FAILED, now);
            case "NICE! SLAYER BOSS SLAIN!", "SLAYER QUEST COMPLETE!" -> endCurrent(Phase.COMPLETED, now);
            default -> { return false; }
        }
        return true;
    }

    void endCurrent(Phase phase, long now) {
        if (state.quest() != null) end(phase, now, state.quest());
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
    }
}
