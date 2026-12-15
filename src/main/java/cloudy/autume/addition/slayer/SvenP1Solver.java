package cloudy.autume.addition.slayer;

import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.List;
import java.util.UUID;

import static cloudy.autume.addition.slayer.SvenP2Solver.Candidate;
import static cloudy.autume.addition.slayer.WolfSlayerEvidence.BossLabel;
import static cloudy.autume.addition.slayer.WolfSlayerEvidence.number;

/** One personal Packmaster flight. A prediction may outline a Chief but never colors its coat. */
final class SvenP1Solver {
    private static final int SAMPLES = 6;
    private static final double MIN_GLIDE = .3;
    private static final double MIN_COS = .9;
    private static final double SNAP_SQ = 1.0;
    private static final double HOLD_SQ = 4.0;
    private static final int TRAIL_TICKS = 20;
    private static final int MAX_GAP = 3;
    private final ArrayDeque<Vec3> path = new ArrayDeque<>(SAMPLES);
    private Candidate preview;
    private Candidate host;
    private UUID trail;
    private UUID heading;
    private int trailTicks;
    private int approachTicks;
    private int gapTicks;
    private boolean hidden;
    private boolean visibleHost;

    static boolean inPhase(BossLabel label) {
        if (label == null || !"Packmaster Soul".equals(label.name()) || label.health() == null
                || !label.tier().isEmpty() && !"V".equals(label.tier())) return false;
        double hp = number(label.health());
        return hp > 40_000_000 && hp <= 60_000_000;
    }

    /** Display only a unique glide. A jump directly from a hover onto a Chief
     * can also be a delayed P2 HP update, so it cannot arm this phase. */
    void fly(Vec3 boss, List<Candidate> chiefs, boolean arranged, List<Vec3> bursts) {
        if (hidden) clear();
        if (path.size() == SAMPLES) path.removeFirst();
        path.addLast(boss);
        if (approachTicks > 0 && --approachTicks == 0) disarm();
        if (trailTicks > 0 && --trailTicks == 0) trail = null;
        if (!arranged) {
            disarm();
            return;
        }
        Vec3 start = path.getFirst();
        double vx = boss.x - start.x, vz = boss.z - start.z;
        double travel = Math.hypot(vx, vz);
        if (travel < MIN_GLIDE) {
            preview = null;
            return;
        }
        Candidate aimed = null;
        boolean ambiguous = false;
        Candidate touching = null;
        for (Candidate wolf : chiefs) {
            if (boss.distanceToSqr(wolf.endpoint()) <= SNAP_SQ) {
                if (touching != null) {
                    disarm();
                    return;
                }
                touching = wolf;
            }
            double dx = wolf.endpoint().x - boss.x, dz = wolf.endpoint().z - boss.z;
            double ahead = Math.hypot(dx, dz);
            if (ahead < .01 || vx * dx + vz * dz < MIN_COS * travel * ahead) continue;
            if (aimed != null) ambiguous = true;
            aimed = wolf;
        }
        if (touching == null && aimed != null && !ambiguous) {
            heading = aimed.id();
            approachTicks = SAMPLES;
        }
        if (touching == null && ambiguous) heading = null;
        preview = null;
        if (!armed()) return;
        rememberTrail(chiefs, bursts);
        if (touching != null) {
            // Do not jump to a more distant wolf when the current one is under the boss.
            preview = touching;
        } else if (!ambiguous) {
            preview = aimed;
        }
    }

    private void rememberTrail(List<Candidate> chiefs, List<Vec3> bursts) {
        UUID hit = null;
        for (Vec3 center : bursts) {
            for (Candidate wolf : chiefs) {
                if (center.distanceToSqr(wolf.feet().add(0, .5, 0)) > SNAP_SQ) continue;
                if (hit != null && !hit.equals(wolf.id())) {
                    trail = null;
                    return;
                }
                hit = wolf.id();
            }
        }
        if (hit != null) {
            trail = hit;
            trailTicks = TRAIL_TICKS;
        }
    }

    // A real, unique landing overrides a mistaken preview on the very first tick.
    // Without a direct match the last visible position, trail and heading must agree.
    void possess(Vec3 destination, List<Candidate> chiefs, String absence, List<Vec3> bursts) {
        if (!armed()) {
            clear();
            return;
        }
        boolean first = !hidden;
        hidden = true;
        visibleHost = false;
        // The last visible burst and the hide event can arrive in the same tick.
        if (first) rememberTrail(chiefs, bursts);
        Candidate held = null;
        Candidate landed = null;
        boolean ambiguous = false;
        for (Candidate wolf : chiefs) {
            if (host != null && host.id().equals(wolf.id())) held = wolf;
            if (destination.distanceToSqr(wolf.endpoint()) <= SNAP_SQ) {
                ambiguous |= landed != null;
                landed = wolf;
            }
        }
        if (host != null && held == null) {
            if (!("OCCLUDED".equals(absence) || "LABEL_GAP".equals(absence)) || ++gapTicks > MAX_GAP) clear();
            return;
        }
        // Keep a continuous confirmed UUID during minor position corrections.
        // The first landing always wins over a provisional heading.
        if (held != null && gapTicks == 0 && destination.distanceToSqr(held.endpoint()) <= HOLD_SQ) {
            host = held;
            visibleHost = true;
            return;
        }
        gapTicks = 0;
        host = !ambiguous && landed != null ? landed : held;
        if (host == null && first && !ambiguous && trail != null && trail.equals(heading)
                && preview != null && preview.id().equals(trail)) {
            Candidate last = contact(path.getLast(), chiefs);
            if (last != null && last.id().equals(trail)
                    && destination.distanceToSqr(last.endpoint()) <= HOLD_SQ) host = last;
        }
        preview = null;
        if (host == null) {
            if (--approachTicks == 0) clear();
            return;
        }
        if (destination.distanceToSqr(host.endpoint()) > HOLD_SQ) clear();
        else visibleHost = true;
    }

    private static Candidate contact(Vec3 point, List<Candidate> chiefs) {
        Candidate match = null;
        for (Candidate wolf : chiefs) {
            if (point.distanceToSqr(wolf.endpoint()) > SNAP_SQ) continue;
            if (match != null) return null;
            match = wolf;
        }
        return match;
    }

    boolean armed() { return approachTicks > 0; }
    boolean flying() { return !hidden && !path.isEmpty(); }
    Candidate preview() { return preview; }
    Candidate lock() { return host; }
    Candidate target() { return visibleHost ? host : null; }

    String details() {
        if (visibleHost) return "HOST_" + host.type();
        if (preview != null) return "GLIDE_" + preview.type();
        if (hidden) return host == null ? "LANDING" : "GAP";
        return flying() ? "HOVER" : "IDLE";
    }

    private void disarm() {
        preview = null;
        heading = trail = null;
        trailTicks = approachTicks = 0;
    }

    void clear() {
        path.clear();
        disarm();
        host = null;
        gapTicks = 0;
        visibleHost = hidden = false;
    }
}
