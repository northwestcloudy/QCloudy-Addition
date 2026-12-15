package cloudy.autume.addition.slayer;

import java.util.ArrayDeque;

import static cloudy.autume.addition.slayer.SvenP2Solver.Chief;
import static cloudy.autume.addition.slayer.SvenP2Solver.Evidence;

/** One local encounter summary. Never stores names, identifiers, coordinates or chat. */
final class SvenP2Report {
    enum End { SIDEBAR, COMPLETE, SLAIN, CANCELLED, FAILED, DEATH, RESTART, COCOON }

    private static final int MAX_SEGMENTS = 4;
    private final ArrayDeque<Segment> recent = new ArrayDeque<>(MAX_SEGMENTS);
    private Segment current;
    // Never reset on world changes. A previous render state may still carry an old token.
    private long lastToken;
    private boolean started;
    private boolean bound;
    private boolean phase;
    private boolean hidden;
    private int attempts;
    private int owned;
    private int candidates;
    private int souls;
    private int angry;
    private int sounds;
    private int selected;
    private int captured;
    private End end;
    private Evidence signal = Evidence.NONE;

    private static final class Segment {
        final int number;
        int ticks, firstTick, pickedTicks, consecutive, longest;
        int switches, losses, extracts, tints, conflicts, masked;
        Chief first, last;
        Evidence firstSignal, lastSignal;
        String reason;
        long firstToken;

        Segment(int number) {
            this.number = number;
        }

        void observe(Evidence evidence, Chief target, String why) {
            ticks++;
            if (evidence == Evidence.NONE) {
                if ("CONFLICT".equals(why)) conflicts++;
                if (consecutive > 0) losses++;
                // Keep the actual dropout cause through subsequent WAITING samples.
                if (consecutive > 0 || firstTick == 0 && (reason == null || !"WAITING".equals(why))) {
                    reason = safeReason(why);
                }
                consecutive = 0;
                return;
            }
            if (firstTick == 0) {
                firstTick = ticks;
                first = target;
                firstSignal = evidence;
                reason = null;
            }
            if (last != null && last != target) {
                switches++;
                consecutive = 0;
            }
            last = target;
            lastSignal = evidence;
            pickedTicks++;
            consecutive++;
            longest = Math.max(longest, consecutive);
        }

        private static String safeReason(String why) {
            if (why == null) return "NONE";
            return switch (why) {
                case "NONE", "WAITING", "NO_CANDIDATE", "HURT", "CONFLICT", "LABEL_GAP",
                        "OCCLUDED", "VULNERABLE", "STUNNED", "UNBOUND", "OUTSIDE_P2",
                        "VISIBLE", "REPLACED", "HIDDEN", "RANGE", "RESET",
                        "PARTIAL", "SINGLE_SOUL", "ANGER_ONLY", "NO_OVERLAP" -> why;
                default -> "OTHER";
            };
        }

        void appendTo(StringBuilder out, boolean active) {
            out.append(" | #").append(number).append(' ');
            if (firstTick == 0) out.append("-@-");
            else out.append(first == null ? "?" : first.name()).append('@').append(firstTick);
            if (last != null && last != first) out.append('>').append(last);
            out.append(" ticks=").append(pickedTicks).append('/').append(ticks)
                    .append(" run=").append(longest).append(" swap=").append(switches)
                    .append(" lost=").append(losses);
            if (reason != null) out.append(':').append(reason);
            out.append(" ext=").append(extracts).append(" tint=").append(tints);
            if (firstTick == 0) {
                out.append(active ? " WAIT" : " MISS");
            } else {
                out.append(" via=").append(firstSignal);
                if (firstSignal != lastSignal) out.append('>').append(lastSignal);
                if (tints == 0) out.append(" NO_DRAW");
            }
            if (conflicts > 0) out.append(" conflict=").append(conflicts);
            if (masked > 0) out.append(" masked=").append(masked);
        }
    }

    void begin() {
        if (end != null) clear();
        started = true;
    }

    void observe(boolean body, boolean p2, boolean invisible, int confirmed, int usable,
                 int soulCount, int angryCount, int soundCount, Evidence evidence) {
        observe(body, p2, invisible, confirmed, usable, soulCount, angryCount, soundCount, evidence, null, "NONE");
    }

    void observe(boolean body, boolean p2, boolean invisible, int confirmed, int usable,
                 int soulCount, int angryCount, int soundCount, Evidence evidence, Chief target, String reason) {
        if (!started || end != null) return;
        bound |= body;
        phase |= p2;
        hidden |= invisible;
        owned = Math.max(owned, confirmed);
        if (!body || !p2 || !invisible) {
            endSegment();
            return;
        }
        if (current == null) {
            if (recent.size() == MAX_SEGMENTS) recent.removeFirst();
            current = new Segment(++attempts);
            recent.addLast(current);
        }
        candidates = Math.max(candidates, usable);
        souls += soulCount;
        angry += angryCount;
        sounds += soundCount;
        boolean picked = evidence != Evidence.NONE;
        if (picked) {
            signal = evidence;
            if (current.firstTick == 0) selected++;
        }
        current.observe(evidence, target, reason);
    }

    void capture() {
        captureP2();
    }

    long captureP2() {
        return captureP2(true);
    }

    /** Only a visible outline can contribute a draw to this segment. */
    long captureP2(boolean outlined) {
        if (current == null || current.consecutive == 0) return 0;
        if (!outlined) {
            current.extracts++;
            current.masked++;
            return 0;
        }
        long token = ++lastToken;
        current.extracts++;
        if (current.firstToken == 0) {
            captured++;
            current.firstToken = token;
        }
        return token;
    }

    /** Count model draws carrying our vanilla outline color, including multiple draws per state. */
    void tint(long token) {
        if (current != null && current.firstToken != 0 && token >= current.firstToken && token <= lastToken) {
            current.tints++;
        }
    }

    void endSegment() {
        current = null;
    }

    void finish(End reason) {
        if (started && end == null) {
            endSegment();
            end = reason;
        }
    }

    String status(String current) {
        if (end != null) return "ENDED" + summary();
        return current + summary();
    }

    String summary() {
        if (!started) return "";
        String reason = !bound ? "NO_BODY" : !phase ? "NO_P2_HP" : !hidden ? "NO_HIDE"
                : attempts == 0 ? "NO_P2_HIDE" : candidates == 0 ? "NO_CANDIDATE"
                : selected == 0 ? "NO_MATCH" : captured == 0 ? "NO_RENDER" : signal.name();
        StringBuilder out = new StringBuilder(" | " + (end == null ? "RUN" : "LAST") + "=" + reason
                + " own=" + owned + " seen=" + candidates
                + " soul=" + souls + " angry=" + angry + " sound=" + sounds
                + " pick=" + selected + "/" + attempts + " render=" + captured
                + (end == null ? "" : " end=" + end));
        for (Segment segment : recent) segment.appendTo(out, segment == current);
        return out.toString();
    }

    void clear() {
        endSegment();
        recent.clear();
        started = bound = phase = hidden = false;
        attempts = owned = candidates = souls = angry = sounds = selected = captured = 0;
        signal = Evidence.NONE;
        end = null;
    }
}
