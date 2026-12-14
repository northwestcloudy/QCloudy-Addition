package cloudy.autume.addition.slayer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

import static cloudy.autume.addition.slayer.SvenP2Solver.*;
import static cloudy.autume.addition.slayer.WolfSlayerEvidence.*;

/** Only a public boss/owner pair may start tracking. A hidden name is not a new fight. */
final class SvenP2Tracker {
    private record Binding(ArmorStand name, Wolf wolf, ArmorStand owner) {}
    private final EnumMap<Chief, Binding> chiefs = new EnumMap<>(Chief.class);
    private final List<Candidate> visible = new ArrayList<>(4);
    private final List<Vec3> souls = new ArrayList<>(8);
    private final List<Vec3> soulBursts = new ArrayList<>(4);
    private final List<Vec3> angry = new ArrayList<>(4);
    private final List<Candidate> confirmed = new ArrayList<>(4);
    private final SvenP2Report report;
    private final List<Cue> sounds = new ArrayList<>(8);
    private final SvenP2Solver solver = new SvenP2Solver();
    private ArmorStand bossName;
    private ArmorStand ownerName;
    private ArmorStand vulnerable;
    private Wolf original;
    private BossLabel lastHealth;
    private Vec3 ownerStart;
    private Vec3 beforePossession;
    private boolean hidden;
    private String status = "UNBOUND";

    SvenP2Tracker(SvenP2Report report) {
        this.report = report;
    }

    boolean hasBody() {
        return original != null && original.isAlive();
    }

    boolean needsBinding(ArmorStand stand, String title, String player) {
        if (stand == bossName || stand == ownerName) return !hasBody();
        if (player.equalsIgnoreCase(owner(title))) {
            if (!hasBody() || ownedCount() < 4) return true;
            return chiefs.values().stream().anyMatch(b -> b.owner() == null || !b.owner().isAlive());
        }
        Chief type = chief(title);
        if (type != null) {
            Binding known = chiefs.get(type);
            return hasBody() && (known == null || !known.name().isAlive() || !known.wolf().isAlive());
        }
        return (!hasBody() || bossName == null || !bossName.isAlive()) && bossLabel(title) != null;
    }

    // Slow path. Never acquire a new encounter from an unpaired Chief or a particle.
    void scan(Minecraft client, Boss pair, List<Mark> marks, List<ArmorStand> adds, UUID cyanBody) {
        String player = client.getUser().getName();
        if (pair != null && client.level.getEntity(pair.labelId()) instanceof ArmorStand name
                && client.level.getEntity(pair.ownerId()) instanceof ArmorStand owner) {
            if (bossName != name) {
                // Only a fresh, unique public owner/boss pair can replace both vanished
                // stands. Never carry an encounter over an ownership contradiction.
                boolean replacedPair = bossName != null && ownerName != null && !bossName.isAlive()
                        && !ownerName.isAlive() && inPhase(lastHealth) && inPhase(bossLabel(text(name)));
                if ((ownerName != owner && !replacedPair) || original == null || !original.isAlive()
                        || !original.isInvisible()) reset();
                bossName = name;
            }
            if (ownerName != owner) ownerStart = null;
            ownerName = owner;
            // The cyan tracker may already have confirmed this exact visible, paired body.
            // In that case a second, wider proximity search must not discard it.
            if (cyanBody != null && client.level.getEntity(cyanBody) instanceof Wolf body
                    && body.isAlive() && !body.isInvisible() && client.player.hasLineOfSight(body)
                    && aligned(body, name, .60)) original = body;
            if (original == null || !original.isAlive()) {
                lastHealth = null;
                ownerStart = null;
                beforePossession = null;
                hidden = false;
                solver.clear();
                original = uniqueVisibleBody(client, name, null);
                if (original != null) {
                    for (ArmorStand add : adds) {
                        if (aligned(original, add, 1)) {
                            original = null;
                            break;
                        }
                    }
                }
            }
            // A confirmed pair can exist for less than one client tick.
            if (hasBody() && !original.isInvisible() && readable(client, name)) {
                remember(bossLabel(text(name)));
                ownerStart = owner.position();
                beforePossession = original.getClientPosition();
            }
        } else if (!canContinue(player, marks)) {
            reset();
            return;
        }

        boolean multiple = marks.stream().anyMatch(mark -> mark.label() != null
                && "Packmaster Soul".equals(mark.label().name()) && !mark.identity().equals(bossName.getUUID()));
        chiefs.values().removeIf(binding -> (!binding.name().isAlive() && binding.owner() == null)
                || !binding.wolf().isAlive()
                || binding.wolf() == original || foreign(binding.owner(), player));
        var seen = EnumSet.noneOf(Chief.class);
        for (ArmorStand add : adds) {
            Chief type = chief(text(add));
            if (type == null) continue;
            Binding known = chiefs.get(type);
            boolean same = known != null && known.name() == add;
            Vec3 pos = readable(client, add) ? add.getClientPosition() : add.position();
            if (!eligibleChief(player, marks, add.getX(), add.getY(), add.getZ(), pos, false)) {
                if (same) chiefs.remove(type);
                continue;
            }
            ArmorStand chiefOwner = null;
            for (Mark mark : marks) {
                if (mark.visible() && player.equalsIgnoreCase(mark.owner())
                        && !mark.identity().equals(ownerName.getUUID())
                        && sameStack(mark, add.getX(), add.getY(), add.getZ(), pos)
                        && client.level.getEntity(mark.identity()) instanceof ArmorStand tag) {
                    chiefOwner = tag;
                    break;
                }
            }
            if (same && chiefOwner == null) chiefOwner = known.owner();
            if (chiefOwner == null && multiple) {
                if (same) chiefs.remove(type);
                continue;
            }
            if (chiefOwner == null && pair == null && !same) continue;
            if (!seen.add(type)) {
                chiefs.remove(type);
                continue;
            }
            if (same) {
                if (known.owner() != chiefOwner) chiefs.put(type, new Binding(add, known.wolf(), chiefOwner));
                continue;
            }
            if (!readable(client, add)) continue;
            Wolf wolf = uniqueVisibleBody(client, add, original);
            if (wolf != null) chiefs.put(type, new Binding(add, wolf, chiefOwner));
        }
    }

    private boolean canContinue(String player, List<Mark> marks) {
        if (bossName == null || original == null || !original.isAlive() || foreign(ownerName, player)
                || !inPhase(lastHealth)) return false;
        // A temporary absence is recoverable. A conflicting player or competing local pair is not.
        for (Mark name : marks) {
            if (name.label() == null) continue;
            boolean known = name.identity().equals(bossName.getUUID());
            for (Mark tag : marks) {
                if (tag.owner() == null || !sameStack(tag, name)) continue;
                boolean local = player.equalsIgnoreCase(tag.owner());
                if ((known && !local) || (!known && local)) return false;
            }
        }
        return true;
    }

    private static boolean foreign(ArmorStand stand, String player) {
        if (stand == null || !stand.isAlive()) return false;
        String name = owner(text(stand));
        return name != null && !player.equalsIgnoreCase(name);
    }

    private static boolean aligned(Wolf wolf, ArmorStand stand, double radius) {
        return under(wolf.position(), stand.position(), radius)
                || under(wolf.getClientPosition(), stand.getClientPosition(), radius);
    }

    private static Wolf uniqueVisibleBody(Minecraft client, ArmorStand name, Wolf exclude) {
        Wolf found = null;
        var box = name.getBoundingBox().inflate(3, 3.5, 3);
        for (Wolf wolf : client.level.getEntitiesOfClass(Wolf.class, box)) {
            if (wolf == exclude || !wolf.isAlive() || wolf.isInvisible()
                    || !aligned(wolf, name, 1.0) || !client.player.hasLineOfSight(wolf)) continue;
            if (found != null) return null;
            found = wolf;
        }
        return found;
    }

    private static String text(ArmorStand stand) {
        var name = stand.getCustomName();
        return name == null ? "" : name.getString();
    }

    private static boolean readable(Minecraft client, ArmorStand stand) {
        return stand != null && stand.isAlive() && stand.isCustomNameVisible()
                && client.player.distanceToSqr(stand) <= 24 * 24 && client.player.hasLineOfSight(stand);
    }

    void observeStatus(ArmorStand stand) {
        if (bossName == null || !stand.isCustomNameVisible()) return;
        // Catch a public HP update followed by a name removal within the very same tick.
        if (stand == bossName) {
            Minecraft client = Minecraft.getInstance();
            if (client.player != null && readable(client, stand)) remember(bossLabel(text(stand)));
        }
        if (vulnerable(text(stand))) {
            Minecraft client = Minecraft.getInstance();
            if (client.player != null && readable(client, stand) && nearEncounter(client, stand)) vulnerable = stand;
        }
    }

    private boolean nearEncounter(Minecraft client, ArmorStand stand) {
        if (readable(client, bossName) && bossName.distanceToSqr(stand) <= 6.25) return true;
        if (readable(client, ownerName) && ownerName.distanceToSqr(stand) <= 6.25) return true;
        for (Binding binding : chiefs.values()) {
            if (binding.owner() != null && readable(client, binding.name())
                    && binding.name().distanceToSqr(stand) <= 6.25) return true;
        }
        return false;
    }

    private void remember(BossLabel label) {
        if (label != null && label.health() != null) lastHealth = label;
    }

    // Only particles actually created by the client and in clear line of sight enter a sample.
    void observeParticle(Minecraft client, boolean soul, double x, double y, double z) {
        recordVisiblePoint(client, soul ? souls : angry, x, y, z);
    }

    int visibleSoulCount() {
        return bossName == null ? -1 : souls.size();
    }

    void observeSoulBurst(Minecraft client, double x, double y, double z) {
        recordVisiblePoint(client, soulBursts, x, y, z);
    }

    private void recordVisiblePoint(Minecraft client, List<Vec3> points, double x, double y, double z) {
        if (bossName == null || client.level == null || client.player == null || points.size() >= 24
                || client.player.distanceToSqr(x, y, z) > 26 * 26) return;
        Vec3 point = new Vec3(x, y, z);
        if (client.level.clip(new ClipContext(client.player.getEyePosition(), point,
                ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, client.player)).getType() == HitResult.Type.MISS) {
            points.add(point);
        }
    }

    void observeSound(SoundInstance sound) {
        if (original == null || sounds.size() >= 12
                || sound.getVolume() <= 0 || !"minecraft".equals(sound.getIdentifier().getNamespace())) return;
        Chief type = switch (sound.getIdentifier().getPath()) {
            case "entity.evoker_fangs.attack" -> Chief.HOWLING;
            case "entity.llama.spit" -> Chief.RANGER;
            case "entity.enderman.teleport" -> Chief.EXPLOSIVE;
            default -> null;
        };
        if (type != null) sounds.add(new Cue(type, new Vec3(sound.getX(), sound.getY(), sound.getZ())));
    }

    // The position check is only for an already bound personal encounter. Neither
    // a nearby invisible wolf nor a Chief can establish ownership here.
    void tick(Minecraft client) {
        if (bossName == null) return;
        visible.clear();
        confirmed.clear();
        try {
            String player = client.getUser().getName();
            if (original == null || !original.isAlive() || foreign(ownerName, player)) {
                solver.clear();
                beforePossession = null;
                status = "UNBOUND";
                return;
            }
            boolean invisible = original.isInvisible();
            boolean ownerVisible = readable(client, ownerName) && player.equalsIgnoreCase(owner(text(ownerName)));
            BossLabel label = readable(client, bossName) ? bossLabel(text(bossName)) : null;
            if (hidden && !invisible) {
                lastHealth = null;
                ownerStart = null;
            }
            hidden = invisible;
            remember(label);
            boolean named = label != null && ownerVisible;
            if (!invisible) {
                beforePossession = original.getClientPosition();
                ownerStart = named && Math.abs(ownerName.getY() - bossName.getY()) <= 1.25
                        && Math.hypot(ownerName.getX() - bossName.getX(), ownerName.getZ() - bossName.getZ()) <= .25
                        ? ownerName.position() : null;
            }
            boolean p2 = inPhase(lastHealth);
            if (!p2 && (invisible || lastHealth == null || number(lastHealth.health()) <= 20_000_000)) {
                solver.clear();
                status = "OUTSIDE_P2";
                return;
            }
            boolean open = (readable(client, bossName) && vulnerable(text(bossName)))
                    || (readable(client, vulnerable) && vulnerable(text(vulnerable)) && nearEncounter(client, vulnerable));
            if (open && invisible) {
                ownerStart = null;
                beforePossession = original.getClientPosition();
            }
            Candidate lock = solver.lock();
            String absence = lock == null ? "WAITING" : "REPLACED";
            for (var entry : chiefs.entrySet()) {
                Binding binding = entry.getValue();
                Wolf wolf = binding.wolf();
                boolean tracked = lock != null && lock.id().equals(wolf.getUUID());
                if (foreign(binding.owner(), player) || (!named && binding.owner() == null)
                        || !wolf.isAlive()) continue;
                if (wolf.isInvisible() || client.player.distanceToSqr(wolf) > 24 * 24) {
                    if (tracked) absence = wolf.isInvisible() ? "HIDDEN" : "RANGE";
                    continue;
                }
                if (!client.player.hasLineOfSight(wolf)) {
                    if (tracked) absence = "OCCLUDED";
                    continue;
                }
                // A missing or lagging label may be backed by the same local owner tag.
                // A positive stun/death or conflicting name must never be overridden.
                String title = readable(client, binding.name()) ? clean(text(binding.name())) : "";
                if (!title.isBlank() && chief(title) != entry.getKey()) {
                    if (tracked) absence = "STUNNED";
                    continue;
                }
                ArmorStand anchor = title.isBlank() ? null : binding.name();
                if (anchor == null || !aligned(wolf, anchor, 1.0)) {
                    if (!readable(client, binding.owner()) || !player.equalsIgnoreCase(owner(text(binding.owner())))
                            || !aligned(wolf, binding.owner(), 1.0)) {
                        if (tracked) absence = "LABEL_GAP";
                        continue;
                    }
                    anchor = binding.owner();
                }
                Vec3 labelPoint = under(wolf.position(), anchor.position(), 1.0) ? anchor.position()
                        : anchor.getClientPosition().add(wolf.position().subtract(wolf.getClientPosition()));
                Candidate candidate = new Candidate(entry.getKey(), wolf.getUUID(), wolf.position(), labelPoint,
                        wolf.hurtTime > 0, wolf.getClientPosition());
                visible.add(candidate);
                if (binding.owner() != null) confirmed.add(candidate);
            }
            if (p2 && invisible && !open && solver.trackOverlap(beforePossession, original.getClientPosition(),
                    confirmed, absence)) {
                status = solver.target() == null ? "WAITING_OVERLAP" : solver.target().type().name();
                return;
            }
            // A name that still exists but is parked away from every Chief supplies no landing.
            // Keep independent cues active in that case. An actual overlap still uses the
            // stricter name solver, including its stale-overlap and ambiguity checks.
            boolean onChief = false;
            if (named && !solver.parked(bossName.position())) {
                for (Candidate wolf : visible) {
                    if (under(wolf.feet(), bossName.position(), 1.0)) {
                        onChief = true;
                        break;
                    }
                }
            }
            if (!invisible || open) {
                solver.update(lastHealth, named ? bossName.position() : null, !invisible, open, confirmed, souls);
            } else if (onChief) {
                solver.update(lastHealth, bossName.position(), false, false, visible, souls);
            } else {
                if (named && solver.evidence() == Evidence.NAME && !"LABEL_GAP".equals(absence)
                        && !"OCCLUDED".equals(absence)) solver.clear();
                solver.withoutName(lastHealth, ownerStart, ownerVisible ? ownerName.position() : null,
                        confirmed, souls, angry, sounds, absence, soulBursts);
            }
            status = !p2 ? "OUTSIDE_P2" : open ? "VULNERABLE" : !invisible ? "VISIBLE"
                    : solver.target() != null ? solver.target().type().name()
                    : named ? "WAITING" : "WAITING_NO_NAME";
        } finally {
            boolean bound = original != null && original.isAlive();
            Candidate selected = solver.target();
            String reason = switch (status) {
                case "UNBOUND", "OUTSIDE_P2", "VISIBLE", "VULNERABLE" -> status;
                default -> solver.reason();
            };
            report.observe(bound, inPhase(lastHealth), bound && original.isInvisible()
                            && !"VULNERABLE".equals(status) && !"UNBOUND".equals(status), ownedCount(),
                    confirmed.size(), souls.size(), angry.size(), sounds.size(), solver.evidence(),
                    selected == null ? null : selected.type(), reason);
            souls.clear();
            soulBursts.clear();
            angry.clear();
            sounds.clear();
        }
    }

    boolean matches(UUID id) {
        var target = solver.target();
        return target != null && target.id().equals(id);
    }

    boolean trackingPossession() {
        return original != null && original.isAlive() && original.isInvisible() && inPhase(lastHealth)
                && !"VULNERABLE".equals(status) && !"UNBOUND".equals(status);
    }

    private int ownedCount() {
        int count = 0;
        for (Binding binding : chiefs.values()) if (binding.owner() != null) count++;
        return count;
    }

    String details() {
        return status + " [" + solver.evidence() + ", " + ownedCount() + "/" + chiefs.size() + "]";
    }

    void reset() {
        report.endSegment();
        solver.clear();
        chiefs.clear();
        visible.clear();
        confirmed.clear();
        angry.clear();
        souls.clear();
        soulBursts.clear();
        sounds.clear();
        bossName = null;
        ownerName = null;
        original = null;
        vulnerable = null;
        lastHealth = null;
        ownerStart = null;
        beforePossession = null;
        hidden = false;
        status = "UNBOUND";
    }
}
