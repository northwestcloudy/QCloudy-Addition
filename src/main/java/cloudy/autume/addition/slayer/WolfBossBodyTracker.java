package cloudy.autume.addition.slayer;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/** Binds the owned public nametag to one renderable wolf without tracking possession. */
final class WolfBossBodyTracker {
    private static final double HORIZONTAL = .60;
    private static final double BELOW_HEAD = .12;
    private static final double ABOVE_HEAD = 2.25;
    private static final long MAX_AGE = TimeUnit.MILLISECONDS.toNanos(450);

    record Body(UUID id, double x, double topY, double z, boolean visible, boolean add) {}
    private record Target(UUID bodyId, long observedAt) {}

    private UUID confirmedBody;
    private UUID pendingLabel;
    private UUID pendingBody;
    private volatile Target target;

    void observe(WolfSlayerEvidence.Mark label, List<Body> nearby, long now) {
        observeCandidate(label, unambiguousBody(label, nearby), now);
    }

    void observeCandidate(WolfSlayerEvidence.Mark label, Body body, long now) {
        if (body == null || (confirmedBody != null && !confirmedBody.equals(body.id()))) {
            suspend();
            return;
        }
        // A reveal may restore the very same, already confirmed body on the
        // first unambiguous scan. New encounters still require two samples.
        if (confirmedBody == null && (!label.identity().equals(pendingLabel) || !body.id().equals(pendingBody))) {
            suspend();
            pendingLabel = label.identity();
            pendingBody = body.id();
            return;
        }
        confirmedBody = body.id();
        target = new Target(body.id(), now);
    }

    UUID target(long now) {
        Target seen = target;
        if (seen == null || now - seen.observedAt() < 0 || now - seen.observedAt() > MAX_AGE) return null;
        return seen.bodyId();
    }

    void suspend() {
        pendingLabel = null;
        pendingBody = null;
        target = null;
    }

    void reset() {
        suspend();
        confirmedBody = null;
    }

    static Body unambiguousBody(WolfSlayerEvidence.Mark label, List<Body> nearby) {
        if (label == null || !label.visible() || label.label() == null) return null;
        Body found = null;
        for (Body body : nearby) {
            double aboveHead = label.y() - body.topY();
            if (aboveHead < -BELOW_HEAD || aboveHead > ABOVE_HEAD
                    || Math.hypot(label.x() - body.x(), label.z() - body.z()) > HORIZONTAL) continue;
            // An invisible body may still be the original. Never fall through to another wolf.
            if (found != null) return null;
            found = body;
        }
        return found != null && found.visible() && !found.add() ? found : null;
    }
}
