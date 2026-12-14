package cloudy.autume.addition.slayer;

import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

import static cloudy.autume.addition.slayer.WolfSlayerEvidence.*;

/** One sample per client tick. The only boss position accepted here is the visible nameplate. */
final class SvenP2Solver {
    enum Chief { WARRIOR, RANGER, HOWLING, EXPLOSIVE }
    record Candidate(Chief type, UUID id, Vec3 feet, Vec3 name, boolean hurt) {
        Candidate(Chief type, UUID id, Vec3 feet, Vec3 name) { this(type, id, feet, name, false); }
    }
    private static final Pattern CHIEF = Pattern.compile(
            "^(Warrior|Ranger|Howling|Explosive) Wolf(?: (.*))?$");
    private static final Pattern DISABLED = Pattern.compile("(?i)\\b(?:stunned|dead)\\b|^0(?:\\.0+)? *(?:/|[❤♥\uE010])");
    private static final Pattern VULNERABLE = Pattern.compile("(?i)\\bVulnerable\\b");

    enum Evidence { NONE, NAME, OWNER, SOUL, MOTION_SOUL, MOTION_ANGRY, SOUND, ANGRY_TRAIL }
    record Cue(Chief type, Vec3 point) {}

    // Position continuity and live cues have different lifetimes. Only a position baseline
    // survives the visible -> hidden edge. No observation belongs to a different UUID.
    private record Motion(Vec3 delta, boolean start, boolean burst, boolean jump) {}
    private record Frame(Candidate wolf, Motion motion, boolean angry, boolean singleSoul, boolean teleport) {}
    private final EnumMap<Chief, Frame> previous = new EnumMap<>(Chief.class);
    private final ArrayDeque<Long> spits = new ArrayDeque<>();
    // A packet can create many particles. Count distinct updates, never particle count.
    private static final int TRAIL_WINDOW = 6;
    private static final int PACK_SIZE = Chief.values().length;
    private UUID trailWolf;
    private long lastTrail;
    private long sample;
    private Evidence evidence = Evidence.NONE;
    private Candidate target;
    private int missingTicks;
    private String reason = "WAITING";
    private static final int MAX_GAP = 3;
    private Vec3 parkedName;

    static Chief chief(String text) {
        var match = CHIEF.matcher(mobText(text));
        if (!match.matches() || match.group(2) != null && DISABLED.matcher(match.group(2)).find()) return null;
        return Chief.valueOf(match.group(1).toUpperCase(Locale.ROOT));
    }

    static boolean vulnerable(String text) {
        return VULNERABLE.matcher(clean(text)).find();
    }

    static boolean inPhase(BossLabel boss) {
        if (boss == null || !"Packmaster Soul".equals(boss.name()) || boss.health() == null
                || !boss.tier().isEmpty() && !"V".equals(boss.tier())) return false;
        double hp = number(boss.health());
        return hp > 20_000_000 && hp <= 40_000_000;
    }

    static boolean under(Vec3 feet, Vec3 name, double radius) {
        double dy = name.y - feet.y;
        double dx = name.x - feet.x, dz = name.z - feet.z;
        return dy >= .35 && dy <= 3.5 && dx * dx + dz * dz <= radius * radius;
    }

    void update(BossLabel boss, Vec3 name, boolean bodyVisible, boolean vulnerable,
                List<Candidate> visible, List<Vec3> souls) {
        if (bodyVisible || vulnerable) {
            clearSelection();
            spits.clear();
            trailWolf = null;
            sample = 0;
            reason = "WAITING";
            // The 40M HP update and disappearance can be delivered in the same tick.
            // Keep only public positions, even before the transition or while Vulnerable.
            var seen = EnumSet.noneOf(Chief.class);
            for (Candidate wolf : visible) {
                seen.add(wolf.type());
                var baseline = new Motion(delta(wolf, last(wolf)), false, false, false);
                previous.put(wolf.type(), new Frame(wolf, baseline, false, false, false));
            }
            previous.keySet().retainAll(seen);
            parkedName = name != null && visible.stream().anyMatch(w -> under(w.feet(), name, 1.0))
                    ? name : null;
            return;
        }
        if (name == null || !inPhase(boss)) {
            clear();
            return;
        }
        Candidate match = null;
        for (Candidate wolf : visible) {
            if (!under(wolf.feet(), name, 1.0) || !under(wolf.feet(), wolf.name(), 1.0)) continue;
            if (match != null) {
                clear();
                reason = "CONFLICT";
                return;
            }
            match = wolf;
        }
        if (match == null) {
            clear();
            return;
        }
        if (parked(name)) {
            withoutName(boss, null, null, visible, souls, List.of());
            return;
        }
        clear();
        select(match, Evidence.NAME);
    }

    boolean parked(Vec3 name) {
        return parkedName != null && parkedName.equals(name);
    }

    private Frame last(Candidate wolf) {
        Frame before = previous.get(wolf.type());
        return before != null && before.wolf().id().equals(wolf.id()) ? before : null;
    }

    private static Vec3 delta(Candidate wolf, Frame before) {
        if (before == null) return Vec3.ZERO;
        Vec3 origin = before.wolf().feet();
        return new Vec3(wolf.feet().x - origin.x, 0, wolf.feet().z - origin.z);
    }

    void withoutName(BossLabel hp, Vec3 ownerStart, Vec3 ownerNow, List<Candidate> visible,
                     List<Vec3> souls, List<Cue> sounds) {
        withoutName(hp, ownerStart, ownerNow, visible, souls, List.of(), sounds);
    }

    void withoutName(BossLabel hp, Vec3 ownerStart, Vec3 ownerNow, List<Candidate> visible,
                     List<Vec3> souls, List<Vec3> angry, List<Cue> sounds) {
        withoutName(hp, ownerStart, ownerNow, visible, souls, angry, sounds, "WAITING");
    }

    void withoutName(BossLabel hp, Vec3 ownerStart, Vec3 ownerNow, List<Candidate> visible,
                     List<Vec3> souls, List<Vec3> angry, List<Cue> sounds, String absence) {
        if (!inPhase(hp)) {
            clear();
            return;
        }
        sample++;
        reason = visible.isEmpty() ? "NO_CANDIDATE" : "WAITING";
        Candidate held = null;
        Candidate selected = null;
        Evidence best = Evidence.NONE;
        boolean conflict = false;
        Candidate emitter = null;
        boolean multipleEmitters = false;
        var seen = EnumSet.noneOf(Chief.class);
        for (Candidate wolf : visible) {
            if (!under(wolf.feet(), wolf.name(), 1.0)) continue;
            seen.add(wolf.type());
            if (target != null && target.id().equals(wolf.id())) held = wolf;
            Evidence signal = observe(wolf, ownerStart, ownerNow, visible, souls, angry, sounds);
            if (previous.get(wolf.type()).angry()) {
                multipleEmitters |= emitter != null;
                emitter = wolf;
            }
            if (signal == Evidence.NONE || strength(signal) < strength(best)) continue;
            conflict = strength(signal) == strength(best);
            selected = wolf;
            best = signal;
        }
        previous.keySet().retainAll(seen);
        if (!seen.contains(Chief.RANGER)) spits.clear();
        // With no movement, require the whole owned pack in view, repeated local emissions
        // on just one UUID, and no positive cue for a competing Chief.
        if (seen.size() != PACK_SIZE || multipleEmitters || sample - lastTrail > TRAIL_WINDOW
                || trailWolf != null && previous.values().stream().noneMatch(f -> trailWolf.equals(f.wolf().id())
                && !f.wolf().hurt() && f.motion().delta().lengthSqr() <= .01)) {
            trailWolf = null;
        }
        if (evidence == Evidence.ANGRY_TRAIL && (multipleEmitters
                || emitter != null && !emitter.id().equals(target.id()))) {
            clearSelection();
            held = null;
            reason = "CONFLICT";
        }
        if (seen.size() == PACK_SIZE && !multipleEmitters && emitter != null
                && previous.get(emitter.type()).motion().delta().lengthSqr() <= .01) {
            boolean repeated = emitter.id().equals(trailWolf);
            trailWolf = emitter.id();
            lastTrail = sample;
            if (repeated && best == Evidence.NONE && target == null) {
                best = Evidence.ANGRY_TRAIL;
                selected = emitter;
            }
        }

        if (target != null && held == null) {
            // Never render through a wall. Only a short gap with the SAME still-bound
            // wolf may resume. Death, a changed owner or a new entity cancels the lock.
            reason = absence;
            if (!("LABEL_GAP".equals(absence) || "OCCLUDED".equals(absence))
                    || ++missingTicks > MAX_GAP) clearSelection();
        } else if (held != null) {
            target = held;
            missingTicks = 0;
        }
        if (target != null && strength(best) < strength(evidence)) return;
        if (conflict) {
            clearSelection();
            reason = "CONFLICT";
        } else if (selected != null) {
            // A second incidental burst cannot steal an established lock.
            if (target != null && !target.id().equals(selected.id()) && best == Evidence.MOTION_ANGRY) return;
            select(selected, best);
        }
    }

    private Evidence observe(Candidate wolf, Vec3 ownerStart, Vec3 ownerNow, List<Candidate> pack,
                             List<Vec3> souls, List<Vec3> angry, List<Cue> sounds) {
        Frame before = last(wolf);
        Vec3 delta = delta(wolf, before);
        double step = delta.lengthSqr();
        boolean clean = before != null && !before.wolf().hurt() && !wolf.hurt();
        if (wolf.hurt()) reason = "HURT";
        // Vanilla can spread a single movement over several ticks. Accept the first
        // coherent part that clears the threshold, never sum ordinary walking forever.
        Vec3 prior = before == null ? Vec3.ZERO : before.motion().delta();
        boolean start = clean && step > .04 && step < 6.25
                && (prior.lengthSqr() <= .01 || step + 1e-8 >= 2.25 * prior.lengthSqr());
        boolean follow = clean && before.motion().start() && step > .04 && delta.dot(prior) > 0;
        double travel = follow ? delta.add(prior).lengthSqr() : step;
        boolean motion = (start && step > .16) || (follow && travel > .16 && travel < 6.25);
        int nearby = 0;
        Vec3 center = wolf.feet().add(0, .5, 0);
        for (Vec3 point : souls) if (center.distanceToSqr(point) <= 2.25) nearby++;
        boolean pair = nearby >= 2 || nearby == 1 && before != null && before.singleSoul();
        boolean anger = !wolf.hurt() && localizedAnger(wolf, pack, angry, center);
        // When the wolf was already running at the transition, a single stray
        // particle is insufficient. Require the effect to follow its run.
        boolean running = clean && step > .16 && step < 6.25 && prior.lengthSqr() > .16
                && delta.dot(prior) > 0 && anger && before.angry();
        boolean burst = running || clean && (motion && (anger || before.angry())
                || anger && before.motion().burst());
        boolean arrival = ownerStart != null && ownerNow != null && !under(wolf.feet(), ownerStart, 1.0)
                && under(wolf.feet(), ownerNow, 1.0) && ownerStart.distanceToSqr(ownerNow) > .25;
        boolean skill = false;
        boolean teleport = false;
        boolean jump = clean && step > .16 && step <= 24 * 24;
        if (wolf.type() == Chief.RANGER) {
            if (before == null) spits.clear();
            while (!spits.isEmpty() && sample - spits.getFirst() > 40) spits.removeFirst();
        }
        for (Cue sound : sounds) {
            if (sound.type() != wolf.type()) continue;
            boolean local = wolf.feet().distanceToSqr(sound.point()) <= 4;
            if (wolf.type() == Chief.EXPLOSIVE && clean) {
                teleport |= local || before.wolf().feet().distanceToSqr(sound.point()) <= 4;
            } else if (local && wolf.type() == Chief.HOWLING) {
                skill = true;
            } else if (local && wolf.type() == Chief.RANGER) {
                spits.addLast(sample);
                if (spits.size() >= 3) {
                    spits.clear();
                    skill = true;
                }
            }
        }
        if (wolf.type() == Chief.EXPLOSIVE && clean) {
            skill = jump && (teleport || before.teleport()) || teleport && before.motion().jump();
        }
        previous.put(wolf.type(), new Frame(wolf, new Motion(delta, start, motion, jump), anger, nearby == 1, teleport));
        if (pair) return Evidence.SOUL;
        if (arrival) return Evidence.OWNER;
        if (skill) return Evidence.SOUND;
        if (clean && step > .16 && step < 6.25 && nearby == 1) return Evidence.MOTION_SOUL;
        return burst ? Evidence.MOTION_ANGRY : Evidence.NONE;
    }

    private static boolean localizedAnger(Candidate wolf, List<Candidate> pack, List<Vec3> angry, Vec3 center) {
        for (Vec3 point : angry) {
            if (center.distanceToSqr(point) > 2.25) continue;
            boolean shared = false;
            for (Candidate other : pack) {
                if (other != wolf && other.feet().add(0, .5, 0).distanceToSqr(point) <= 2.25) {
                    shared = true;
                    break;
                }
            }
            if (!shared) return true;
        }
        return false;
    }

    private static int strength(Evidence type) {
        return switch (type) {
            case NONE -> 0;
            case ANGRY_TRAIL -> 1;
            case MOTION_ANGRY -> 2;
            case SOUND, MOTION_SOUL -> 3;
            case NAME, OWNER, SOUL -> 4;
        };
    }

    private void select(Candidate wolf, Evidence signal) {
        target = wolf;
        evidence = signal;
        missingTicks = 0;
        reason = "NONE";
    }

    private void clearSelection() {
        target = null;
        evidence = Evidence.NONE;
        missingTicks = 0;
    }

    String reason() { return target() != null ? "NONE" : reason; }
    Candidate lock() { return target; }
    Evidence evidence() { return target() == null ? Evidence.NONE : evidence; }

    Candidate target() { return missingTicks == 0 ? target : null; }

    void clear() {
        clearSelection();
        previous.clear();
        trailWolf = null;
        spits.clear();
        sample = 0;
        reason = "WAITING";
        parkedName = null;
    }
}
