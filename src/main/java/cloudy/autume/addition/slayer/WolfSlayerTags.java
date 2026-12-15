package cloudy.autume.addition.slayer;

import cloudy.autume.addition.tracker.HypixelSessionTracker;
import cloudy.autume.addition.tracker.LocationTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.decoration.ArmorStand;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import static cloudy.autume.addition.compat.MinecraftClientCompat.clientDestination;
import static cloudy.autume.addition.slayer.WolfSlayerEvidence.*;

/** Render-only filtering. The helper still sees the original public names and visibility flags. */
public final class WolfSlayerTags {
    private record Decision(Component name, boolean hide) {}
    private static final Map<Entity, Decision> decisions = new IdentityHashMap<>();
    private static ClientLevel level;

    private WolfSlayerTags() {}

    static void clear() {
        decisions.clear();
        level = null;
    }

    static void beginTick(Minecraft client, boolean enabled) {
        clear();
        if (!enabled || client.level == null || client.player == null
                || LocationTracker.isDungeon() || LocationTracker.isRift()) return;
        boolean shared = LocationTracker.isSkyBlock();
        boolean alpha = !shared && WolfSlayerClient.alphaHost(client);
        var context = WolfSlayerContext.resolve(shared, HypixelSessionTracker.serverType(), alpha,
                alpha ? LocationTracker.liveSlayerRows(client) : List.of());
        if (context != WolfSlayerContext.Context.UNCONFIRMED) level = client.level;
    }

    public static boolean shouldHide(Entity entity) {
        if (entity.level() != level || !(entity instanceof ArmorStand || entity instanceof Wolf)) return false;
        Component name = entity.getCustomName();
        if (name == null) return false;
        // Reuse the decision across frames, but never after the server replaces a name.
        Decision cached = decisions.get(entity);
        if (cached != null && cached.name() == name) return cached.hide();
        Tag kind = tag(name.getString());
        boolean hide = kind == Tag.SUMMON || kind == Tag.OWNER && hasWolfLabel(entity);
        decisions.put(entity, new Decision(name, hide));
        return hide;
    }

    // Every Slayer uses the same ownership text. Check the matching name stack
    // only when an owner row would actually render. Mixed stacks stay visible.
    private static boolean hasWolfLabel(Entity owner) {
        var mark = new Mark(owner.getUUID(), owner.getX(), owner.getY(), owner.getZ(),
                null, null, true, clientDestination(owner));
        boolean found = false;
        var box = owner.getBoundingBox().inflate(1, 1.5, 1);
        for (Entity nearby : owner.level().getEntities(owner, box)) {
            if (!(nearby instanceof ArmorStand || nearby instanceof Wolf) || !nearby.isAlive()
                    || !nearby.isCustomNameVisible() || nearby.getCustomName() == null
                    || !sameStack(mark, nearby.getX(), nearby.getY(), nearby.getZ(), clientDestination(nearby))) continue;
            Tag other = tag(nearby.getCustomName().getString());
            if (other == Tag.OTHER_BOSS) return false;
            if (other == Tag.BODY || other == Tag.SUMMON) found = true;
        }
        return found;
    }
}
