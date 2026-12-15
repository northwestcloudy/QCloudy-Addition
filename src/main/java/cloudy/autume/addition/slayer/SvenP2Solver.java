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

/** One sample per client tick, using only the encounter bound by SvenP2Tracker. */
final class SvenP2Solver {
    enum Chief { WARRIOR, RANGER, HOWLING, EXPLOSIVE }
    record Candidate(Chief type, UUID id, Vec3 feet, Vec3 name, boolean hurt, Vec3 endpoint) {
        Candidate(Chief type, UUID id, Vec3 feet, Vec3 name, boolean hurt) {
            this(type, id, feet, name, hurt, feet);
        }
        Candidate(Chief type, UUID id, Vec3 feet, Vec3 name) { this(type, id, feet, name, false); }
    }
    private static final Pattern CHIEF = Pattern.compile(
            "^(Warrior|Ranger|Howling|Explosive) Wolf(?: (.*))?$");
    private static final Pattern DISABLED = Pattern.compile("(?i)\\b(?:stunned|dead)\\b|^0(?:\\.0+)? *(?:/|[❤♥\uE010])");
    private static final Pattern VULNERABLE = Pattern.compile("(?i)\\bVulnerable\\b");

    enum Evidence { NONE, NAME, OWNER, SOUL, MOTION_SOUL, MOTION_ANGRY, SOUND, SOUL_ASSIST, SOUL_BURST, OVERLAP }
    record Cue(Chief type, Vec3 point) {}

    // Position continuity and live cues have different lifetimes. No observation
    // belongs to a different UUID.
    private record Motion(Vec3 delta, boolean start, boolean burst, boolean jump) {}
    private record Frame(Candidate wolf, Motion motion, long angryAt, long soulAt, boolean teleport) {}
    private final EnumMap<Chief, Frame> previous = new EnumMap<>(Chief.class);
    private final ArrayDeque<Long> spits = new ArrayDeque<>();
    private static final int SOUL_WINDOW = 2;
    private static final int PACK_SIZE = Chief.values().length;
    private long sample;
    private Evidence evidence = Evidence.NONE;
    private Candidate target;
    private int missingTicks;
    private String reason = "WAITING";
    private static final int MAX_GAP = 3;
    private Vec3 parkedName;
    private static final double ACQUIRE_SQ = 1.0;
    private static final double RETAIN_SQ = 2.0 * 2.0;
    private static final double JITTER_SQ = 1.0 / (16 * 16);
    private static final int LANDING_WINDOW = 2;
    private UUID visibleContact;
    private int landingTicks;
    private boolean trackingEndpoint;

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

    private static Candidate uniqueContact(Vec3 destination, List<Candidate> confirmed) {
        Candidate contact = null;
        for (Candidate wolf : confirmed) {
            if (destination.distanceToSqr(wolf.endpoint()) > ACQUIRE_SQ) continue;
            if (contact != null) return null;
            contact = wolf;
        }
        return contact;
    }

    // The new body destination can precede the invisibility metadata. Remember
    // only a fresh, unique entry, never refresh it just for staying together.
    void observeVisibleLanding(Vec3 from, Vec3 destination, List<Candidate> confirmed) {
        Candidate contact = uniqueContact(destination, confirmed);
        if (contact == null) {
            clearVisibleLanding();
            return;
        }
        if (from == null) landingTicks = 0;
        else if (contact.id().equals(visibleContact)) landingTicks = Math.max(0, landingTicks - 1);
        else landingTicks = from.distanceToSqr(contact.endpoint()) > ACQUIRE_SQ ? LANDING_WINDOW : 0;
        visibleContact = contact.id();
    }

    private void clearVisibleLanding() {
        visibleContact = null;
        landingTicks = 0;
    }

    // The tracker bounds the HP wait. Keep only an uninterrupted, already
    // observed arrival. No selection or public cue can survive this gap.
    void awaitHealth(Vec3 destination, List<Candidate> confirmed) {
        Candidate contact = landingTicks > 0 ? uniqueContact(destination, confirmed) : null;
        if (contact == null || !contact.id().equals(visibleContact)) clearVisibleLanding();
        clearTracking();
    }

    /**
     * A stationary pre-hide position only counts on the first hidden sample
     * when the very same Chief still uniquely matches a fresh visible landing.
     * Once the bound body moves, its latest destination takes precedence for the
     * rest of this possession, including travel, occlusion and conflicting cues.
     * Never compare an interpolated body in flight to an already updated Chief.
     */
    boolean trackOverlap(Vec3 beforeHide, Vec3 destination, List<Candidate> confirmed, String absence) {
        Candidate match = null;
        Candidate held = null;
        boolean ambiguous = false;
        boolean entered = false;
        for (Candidate wolf : confirmed) {
            double distance = destination.distanceToSqr(wolf.endpoint());
            if (trackingEndpoint && target != null && target.id().equals(wolf.id())) held = wolf;
            if (distance <= ACQUIRE_SQ) {
                entered |= !trackingEndpoint && beforeHide != null && beforeHide.distanceToSqr(wolf.endpoint()) > ACQUIRE_SQ;
                ambiguous |= match != null;
                match = wolf;
            }
        }
        if (!trackingEndpoint) {
            boolean landed = landingTicks > 0 && match != null && !ambiguous && match.id().equals(visibleContact);
            clearVisibleLanding();
            if (beforeHide == null) return false;
            // Tiny corrections at the departure point are not a landing. A real
            // crossing into contact still counts on its first sample.
            if (!landed && !entered && beforeHide.distanceToSqr(destination) < JITTER_SQ) return false;
            clear();
            trackingEndpoint = true;
        }
        boolean retained = held != null && destination.distanceToSqr(held.endpoint()) <= RETAIN_SQ;
        // A returning host may use the wider hold radius only in the absence
        // of a new landing. Never draw the previous target during a gap.
        if (retained && (missingTicks == 0 || match == null)) {
            select(held, Evidence.OVERLAP);
        } else if (match != null && !ambiguous) {
            select(match, Evidence.OVERLAP);
        } else {
            boolean missing = target != null && held == null;
            if (ambiguous || !missing || !temporaryGap(absence) || ++missingTicks > MAX_GAP) clearSelection();
            reason = ambiguous ? "CONFLICT" : missing ? absence
                    : confirmed.isEmpty() ? "NO_CANDIDATE" : "NO_OVERLAP";
        }
        return true;
    }

    private static boolean temporaryGap(String absence) {
        return "LABEL_GAP".equals(absence) || "OCCLUDED".equals(absence);
    }

    void update(BossLabel boss, Vec3 name, boolean bodyVisible, boolean vulnerable,
                List<Candidate> visible, List<Vec3> souls) {
        if (bodyVisible || vulnerable) {
            trackingEndpoint = false;
            if (vulnerable) clearVisibleLanding();
            clearSelection();
            spits.clear();
            sample = 0;
            reason = "WAITING";
            // The 40M HP update and disappearance can be delivered in the same tick.
            // Keep only public positions, even before the transition or while Vulnerable.
            var seen = EnumSet.noneOf(Chief.class);
            for (Candidate wolf : visible) {
                seen.add(wolf.type());
                var baseline = new Motion(delta(wolf, last(wolf)), false, false, false);
                previous.put(wolf.type(), new Frame(wolf, baseline, 0, 0, false));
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
        withoutName(hp, ownerStart, ownerNow, visible, souls, angry, sounds, absence, List.of());
    }

    void withoutName(BossLabel hp, Vec3 ownerStart, Vec3 ownerNow, List<Candidate> visible,
                     List<Vec3> souls, List<Vec3> angry, List<Cue> sounds, String absence, List<Vec3> soulBursts) {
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
            if (localCount(wolf, visible, soulBursts) > 0) signal = Evidence.SOUL_BURST;
            if (previous.get(wolf.type()).angryAt() == sample) {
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
        // Check only after every frame is current, so iteration order cannot decide
        // whether a rival SOUL invalidates a tentative pick.
        if ((best == Evidence.SOUL_ASSIST && seen.size() != PACK_SIZE)
                || (best == Evidence.SOUL_ASSIST || best == Evidence.MOTION_ANGRY) && rivalEffect(selected, false)) {
            best = Evidence.NONE;
            selected = null;
            conflict = true;
        }

        // Anger by itself can be a normal attack. Even many pulses cannot establish
        // possession. Keep it for movement and SOUL corroboration on the same UUID.
        if ("WAITING".equals(reason)) {
            if (multipleEmitters || emitter != null && rivalEffect(emitter, true)) reason = "CONFLICT";
            else if (seen.size() < PACK_SIZE && !seen.isEmpty()) reason = "PARTIAL";
            else if (previous.values().stream().anyMatch(f -> f.soulAt() == sample)) reason = "SINGLE_SOUL";
            else if (emitter != null) reason = "ANGER_ONLY";
        }

        if (target != null && held == null) {
            // Never render through a wall. Only a short gap with the SAME still-bound
            // wolf may resume. Death, a changed owner or a new entity cancels the lock.
            reason = absence;
            if (!temporaryGap(absence) || ++missingTicks > MAX_GAP) clearSelection();
        } else if (held != null) {
            target = held;
            missingTicks = 0;
        }
        if (target != null && strength(best) < strength(evidence)) return;
        if (conflict) {
            clearSelection();
            reason = "CONFLICT";
        } else if (selected != null) {
            // A single possession has one host. Alternate equal-strength particle
            // bursts and sounds must not move the rim back and forth. A stronger
            // observation can still correct the host on its first tick.
            if (target != null && !target.id().equals(selected.id())
                    && strength(best) <= strength(evidence)) return;
            select(selected, best);
        }
    }

    private boolean recent(long tick, int window) {
        return tick > 0 && sample - tick <= window;
    }

    private boolean rivalEffect(Candidate candidate, boolean includeAnger) {
        for (Frame other : previous.values()) {
            if (other.wolf().id().equals(candidate.id())) continue;
            if (recent(other.soulAt(), SOUL_WINDOW)
                    || includeAnger && recent(other.angryAt(), SOUL_WINDOW)) return true;
        }
        return false;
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
        int nearby = localCount(wolf, pack, souls);
        boolean anger = !wolf.hurt() && localCount(wolf, pack, angry) > 0;
        long priorSoul = before == null ? 0 : before.soulAt();
        long priorAnger = before == null ? 0 : before.angryAt();
        boolean pair = nearby >= 2 || nearby == 1 && recent(priorSoul, 1);
        // Two different visible effects may be split over client updates. A second
        // SOUL with one quiet tick between samples can also corroborate the first.
        boolean assisted = !wolf.hurt() && (nearby == 1 && (anger || recent(priorAnger, 1)
                || recent(priorSoul, SOUL_WINDOW)) || anger && recent(priorSoul, 1));
        // When the wolf was already running at the transition, a single stray
        // particle is insufficient. Require the effect to follow its run.
        boolean running = clean && step > .16 && step < 6.25 && prior.lengthSqr() > .16
                && delta.dot(prior) > 0 && anger && recent(priorAnger, 1);
        boolean burst = running || clean && (motion && (anger || recent(priorAnger, 1))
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
        previous.put(wolf.type(), new Frame(wolf, new Motion(delta, start, motion, jump),
                anger ? sample : priorAnger, nearby > 0 ? sample : priorSoul, teleport));
        if (pair) return Evidence.SOUL;
        if (arrival) return Evidence.OWNER;
        if (skill) return Evidence.SOUND;
        if (clean && step > .16 && step < 6.25 && nearby == 1) return Evidence.MOTION_SOUL;
        if (assisted && pack.size() == PACK_SIZE) return Evidence.SOUL_ASSIST;
        return burst ? Evidence.MOTION_ANGRY : Evidence.NONE;
    }

    private static int localCount(Candidate wolf, List<Candidate> pack, List<Vec3> particles) {
        if (particles.isEmpty()) return 0;
        int count = 0;
        Vec3 center = wolf.feet().add(0, .5, 0);
        for (Vec3 point : particles) {
            if (center.distanceToSqr(point) > 2.25) continue;
            boolean shared = false;
            for (Candidate other : pack) {
                if (other != wolf && other.feet().add(0, .5, 0).distanceToSqr(point) <= 2.25) {
                    shared = true;
                    break;
                }
            }
            if (!shared && ++count == 2) break;
        }
        return count;
    }

    private static int strength(Evidence type) {
        return switch (type) {
            case NONE -> 0;
            case MOTION_ANGRY -> 1;
            case SOUL_ASSIST -> 2;
            case SOUND, MOTION_SOUL -> 3;
            case OWNER, SOUL -> 4;
            case NAME, SOUL_BURST -> 5;
            case OVERLAP -> 6;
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
        clearVisibleLanding();
        clearTracking();
    }

    private void clearTracking() {
        trackingEndpoint = false;
        clearSelection();
        previous.clear();
        spits.clear();
        sample = 0;
        reason = "WAITING";
        parkedName = null;
    }
}
