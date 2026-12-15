package cloudy.autume.addition.render;

import cloudy.autume.addition.config.ConfigManager;
import cloudy.autume.addition.config.PlayerVisualMigration;
import cloudy.autume.addition.config.PlayerVisualSettings;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class PlayerVisuals {
    private static final float BODY_HEIGHT = 12.0f;
    private static final float LEG_HEIGHT = 12.0f;
    private static final float HEAD_HEIGHT = 8.0f;
    // HumanoidModel.setupAnim lowers the head pivot by this many model pixels when crouching.
    private static final float CROUCH_HEAD_DROP = 4.2f;
    private static final float AVATAR_BLOCKS_PER_PIXEL = 0.9375f / 16.0f;
    private static final boolean HAS_SOURCE = installed("dynamic_player_model");
    private static final boolean EXTERNAL_MODEL = installed("scaleme");
    private static final boolean EXTERNAL_VIEW = installed("viewmodel");

    /** Armor and skin use separate instances of the same PlayerModel class. */
    public interface ArmorModel {
        void qca$markArmor(EquipmentSlot slot);
    }

    private PlayerVisuals() {}

    private static boolean installed(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    public static PlayerVisualSettings settings() {
        return ConfigManager.get().playerVisuals;
    }

    public static boolean modelManagedExternally() {
        return EXTERNAL_MODEL || (HAS_SOURCE && !PlayerVisualMigration.takenOver());
    }

    public static boolean viewManagedExternally() {
        return EXTERNAL_VIEW || (HAS_SOURCE && !PlayerVisualMigration.takenOver());
    }

    public static boolean scales(AvatarRenderState state) {
        return state != null && scalesPlayer(state.entityType, state.id);
    }

    public static boolean scalesPlayer(EntityType<?> type, int entityId) {
        if (modelManagedExternally() || !settings().modelEnabled) return false;
        var local = Minecraft.getInstance().player;
        // Mannequins also use AvatarRenderState and PlayerModel.
        return local != null && type == local.getType()
                && (entityId == local.getId() ? settings().ownPlayer : settings().otherPlayers);
    }

    public static boolean viewEnabled() {
        return !viewManagedExternally() && settings().viewEnabled;
    }

    public static boolean twoHandedMaps(boolean vanilla) {
        return vanilla && (!viewEnabled() || settings().twoHandedMaps);
    }

    public static boolean holdsMap(ItemStack main, ItemStack off) {
        return main.has(DataComponents.MAP_ID) || off.has(DataComponents.MAP_ID);
    }

    public static void applyView(PoseStack pose, InteractionHand hand, HumanoidArm mainArm, boolean empty) {
        var config = settings();
        boolean main = hand == InteractionHand.MAIN_HAND;
        var view = main ? config.main : config.off;
        if (view.pitch != 0) pose.last().rotate(Axis.XP.rotationDegrees(view.pitch));
        if (view.yaw != 0) pose.last().rotate(Axis.YP.rotationDegrees(view.yaw));
        if (view.roll != 0) pose.last().rotate(Axis.ZP.rotationDegrees(view.roll));
        pose.translate(view.x / 100.0f, view.y / 100.0f, view.z / 100.0f);
        float scale = view.scalePercent / 100.0f;
        pose.scale(scale, scale, scale);
        if (empty && config.compactEmptyHand) {
            HumanoidArm arm = main ? mainArm : mainArm.getOpposite();
            pose.translate(arm == HumanoidArm.RIGHT ? 0.025f : -0.025f, 0.05f, -0.08f);
            float emptyScale = config.emptyHandPercent / 100.0f;
            pose.scale(emptyScale, emptyScale, emptyScale);
        }
    }

    public static void applyModel(PlayerModel model, EquipmentSlot armorSlot, PlayerVisualSettings config) {
        float bodyScale = config.bodyPercent / 100.0f;
        float headScale = config.headPercent / 100.0f;
        if (bodyScale == 1.0f && headScale == 1.0f) return;
        float feetY = Math.max(model.rightLeg.y, model.leftLeg.y) + LEG_HEIGHT;

        place(model.head, headScale, bodyScale, feetY);
        place(model.body, bodyScale, bodyScale, feetY);
        place(model.rightArm, bodyScale, bodyScale, feetY);
        place(model.leftArm, bodyScale, bodyScale, feetY);
        place(model.rightLeg, bodyScale, bodyScale, feetY);
        place(model.leftLeg, bodyScale, bodyScale, feetY);

        // Armor has its own skeleton. Its pivots and lengths must always match the skin.
        // With thickness scaling off, retain the shell around each limb, never its old height.
        if (armorSlot == null || config.scaleArmor) return;
        switch (armorSlot) {
            case HEAD -> retainArmorThickness(model.head, headScale, 8, 8, 1.0f);
            case CHEST -> {
                retainArmorThickness(model.body, bodyScale, 8, 4, 1.0f);
                retainArmorThickness(model.rightArm, bodyScale, 4, 4, 1.0f);
                retainArmorThickness(model.leftArm, bodyScale, 4, 4, 1.0f);
            }
            case LEGS, FEET -> {
                // HumanoidModel's inner shell is 0.5 px, outer 1 px, legs inset by 0.1 px.
                if (armorSlot == EquipmentSlot.LEGS) retainArmorThickness(model.body, bodyScale, 8, 4, 0.5f);
                float padding = armorSlot == EquipmentSlot.LEGS ? 0.4f : 0.9f;
                retainArmorThickness(model.rightLeg, bodyScale, 4, 4, padding);
                retainArmorThickness(model.leftLeg, bodyScale, 4, 4, padding);
            }
            default -> { }
        }
    }

    private static void retainArmorThickness(ModelPart part, float scale, int width, int depth, float padding) {
        // Keep vanilla side padding down to half size. Bound the extra width on tiny avatars.
        float extra = 2 * padding * (Math.min(1.0f, 2 * scale) - scale);
        part.xScale *= 1 + extra / ((width + 2 * padding) * scale);
        part.zScale *= 1 + extra / ((depth + 2 * padding) * scale);
    }

    private static void place(ModelPart part, float scale, float bodyScale, float feetY) {
        part.setPos(part.x * bodyScale, feetY + (part.y - feetY) * bodyScale, part.z * bodyScale);
        part.xScale *= scale;
        part.yScale *= scale;
        part.zScale *= scale;
    }

    public static void restoreHeldItemSize(PoseStack pose, PlayerVisualSettings config) {
        if (config.scaleHeldItems || config.bodyPercent == 100) return;
        float inverse = 100.0f / config.bodyPercent;
        pose.scale(inverse, inverse, inverse);
    }

    public static Vec3 nameTagAttachment(Vec3 vanilla, float avatarScale, PlayerVisualSettings config) {
        return nameTagAttachment(vanilla, avatarScale, config, false);
    }

    public static Vec3 nameTagAttachment(Vec3 vanilla, float avatarScale, PlayerVisualSettings config,
                                         boolean crouching) {
        float pivotHeight = BODY_HEIGHT + LEG_HEIGHT - (crouching ? CROUCH_HEAD_DROP : 0.0f);
        float missingPixels = (pivotHeight * (100 - config.bodyPercent)
                + HEAD_HEIGHT * (100 - config.headPercent)) / 100.0f;
        return missingPixels == 0.0f ? vanilla
                : vanilla.add(0.0, -missingPixels * AVATAR_BLOCKS_PER_PIXEL * avatarScale, 0.0);
    }
}
