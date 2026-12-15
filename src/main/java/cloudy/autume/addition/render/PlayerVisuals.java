package cloudy.autume.addition.render;

import cloudy.autume.addition.config.ConfigManager;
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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class PlayerVisuals {
    private static final float BODY_HEIGHT = 12.0f;
    private static final float LEG_HEIGHT = 12.0f;
    private static final float HEAD_HEIGHT = 8.0f;
    private static final float AVATAR_BLOCKS_PER_PIXEL = 0.9375f / 16.0f;
    private static final boolean EXTERNAL_MODEL = installed("dynamic_player_model") || installed("scaleme");
    private static final boolean EXTERNAL_VIEW = installed("dynamic_player_model") || installed("viewmodel");

    private PlayerVisuals() {}

    private static boolean installed(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    public static PlayerVisualSettings settings() {
        return ConfigManager.get().playerVisuals;
    }

    public static boolean scales(AvatarRenderState state) {
        return state != null && scalesPlayer(state.id);
    }

    public static boolean scalesPlayer(int entityId) {
        if (EXTERNAL_MODEL || !settings().modelEnabled) return false;
        var local = Minecraft.getInstance().player;
        return local != null && (entityId == local.getId() ? settings().ownPlayer : settings().otherPlayers);
    }

    public static boolean viewEnabled() {
        return !EXTERNAL_VIEW && settings().viewEnabled;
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

    public static void applyModel(PlayerModel model) {
        float bodyScale = settings().bodyPercent / 100.0f;
        float headScale = settings().headPercent / 100.0f;
        if (bodyScale == 1.0f && headScale == 1.0f) return;
        float feetY = Math.max(model.rightLeg.y, model.leftLeg.y) + LEG_HEIGHT;

        place(model.head, headScale, bodyScale, feetY);
        place(model.body, bodyScale, bodyScale, feetY);
        place(model.rightArm, bodyScale, bodyScale, feetY);
        place(model.leftArm, bodyScale, bodyScale, feetY);
        place(model.rightLeg, bodyScale, bodyScale, feetY);
        place(model.leftLeg, bodyScale, bodyScale, feetY);
    }

    private static void place(ModelPart part, float scale, float bodyScale, float feetY) {
        part.setPos(part.x * bodyScale, feetY + (part.y - feetY) * bodyScale, part.z * bodyScale);
        part.xScale *= scale;
        part.yScale *= scale;
        part.zScale *= scale;
    }

    public static void applyArmor(PoseStack pose, EquipmentSlot slot) {
        float body = settings().bodyPercent / 100.0f;
        float scale = slot == EquipmentSlot.HEAD ? settings().headPercent / 100.0f : body;
        pose.translate(0.0f, (BODY_HEIGHT + LEG_HEIGHT) * (1.0f - body) / 16.0f, 0.0f);
        pose.scale(scale, scale, scale);
    }

    public static Vec3 nameTagAttachment(Vec3 vanilla, float avatarScale, PlayerVisualSettings config) {
        float missingPixels = ((BODY_HEIGHT + LEG_HEIGHT) * (100 - config.bodyPercent)
                + HEAD_HEIGHT * (100 - config.headPercent)) / 100.0f;
        return missingPixels == 0.0f ? vanilla
                : vanilla.add(0.0, -missingPixels * AVATAR_BLOCKS_PER_PIXEL * avatarScale, 0.0);
    }
}
