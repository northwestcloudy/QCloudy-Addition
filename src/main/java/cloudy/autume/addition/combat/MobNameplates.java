package cloudy.autume.addition.combat;

import cloudy.autume.addition.compat.MinecraftClientCompat;
import cloudy.autume.addition.hunting.HuntingTracker;
import cloudy.autume.addition.mixin.BossHealthOverlayAccessor;
import cloudy.autume.addition.tracker.HypixelSessionTracker;
import cloudy.autume.addition.tracker.IslandArea;
import cloudy.autume.addition.tracker.LocationTracker;
import cloudy.autume.addition.tracker.TabListTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/** Client render decisions only. Never change a server entity, its name or its team. */
public final class MobNameplates {
    private record Decision(long tick, String text, boolean hide) {}
    private static final Map<Entity, Decision> decisions = new WeakHashMap<>();
    private static List<String> sidebar, tab;
    private static IslandArea area;
    private static boolean dungeon;
    private static List<String> objectives = List.of();
    private static final Set<String> bossTitles = new HashSet<>();
    private static long barTick = Long.MIN_VALUE;
    private static int barCount;

    private MobNameplates() {}

    public static boolean shouldHide(Entity entity, Component label) {
        if (label == null || !(entity instanceof ArmorStand || entity instanceof Mob || entity instanceof Display.TextDisplay)
                || entity instanceof EnderDragon || entity instanceof WitherBoss
                || !LocationTracker.isSkyBlock()
                || HypixelSessionTracker.hasAuthoritativeLocation() && !HypixelSessionTracker.isSkyBlockConfirmed()) return false;

        // Both trackers replace immutable snapshots. A target can change even within one render tick.
        if (sidebar != LocationTracker.scoreboardLines() || tab != TabListTracker.lines()
                || area != LocationTracker.area() || dungeon != LocationTracker.isDungeon()) {
            area = LocationTracker.area();
            dungeon = LocationTracker.isDungeon();
            sidebar = LocationTracker.scoreboardLines();
            tab = TabListTracker.lines();
            objectives = MobNameplateRules.objectives(sidebar, tab);
            barTick = Long.MIN_VALUE;
            decisions.clear();
        }
        if (area == IslandArea.TORRHUS_CANYON && HuntingTracker.isBeeheemoth(entity)) return false;
        String text = label.getString();
        long tick = entity.level().getGameTime();
        updateBossTitles(tick);
        Decision decision = decisions.get(entity);
        if (decision != null && decision.tick == tick && decision.text.equals(text)) return decision.hide;
        String name = MobNameplateRules.ordinaryName(text, area, dungeon);
        boolean hide = name != null && !bossTitles.contains(name)
                && !MobNameplateRules.targeted(name, objectives) && !hasMarker(entity);
        decisions.put(entity, new Decision(tick, text, hide));
        return hide;
    }

    private static void updateBossTitles(long tick) {
        var overlay = MinecraftClientCompat.bossOverlay(Minecraft.getInstance());
        var events = ((BossHealthOverlayAccessor) overlay).qca$bossEvents();
        if (barTick == tick && barCount == events.size()) return;
        if (barCount != events.size()) decisions.clear();
        barTick = tick;
        barCount = events.size();
        bossTitles.clear();
        for (var event : events.values()) {
            bossTitles.add(MobNameplateRules.bossTitle(event.getName().getString()));
        }
    }

    private static boolean hasMarker(Entity entity) {
        // Some quest and starred labels occupy a separate line above the same name stack.
        double y = entity.getY() + (entity instanceof Mob ? entity.getBbHeight() : 0);
        var box = new AABB(entity.getX() - 0.4, y - 0.75, entity.getZ() - 0.4,
                entity.getX() + 0.4, y + 1.25, entity.getZ() + 0.4);
        return !entity.level().getEntities(entity, box, other -> {
            // The bounding boxes can overlap even when the labels belong to adjacent mobs.
            double dx = other.getX() - entity.getX(), dz = other.getZ() - entity.getZ();
            if (dx * dx + dz * dz > 0.25 * 0.25) return false;
            if (other instanceof ArmorStand && other.isCustomNameVisible()) {
                Component line = other.getCustomName();
                return line != null && MobNameplateRules.isMarker(line.getString());
            }
            if (other instanceof Display.TextDisplay text && text.textRenderState() != null)
                return MobNameplateRules.isMarker(text.textRenderState().text().getString());
            return false;
        }).isEmpty();
    }
}
