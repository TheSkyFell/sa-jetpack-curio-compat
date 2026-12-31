package com.mintmachine.jetpackcompat.client;

import static com.mintmachine.jetpackcompat.JetpackItems.AIR_JETPACKS;
import static com.mintmachine.jetpackcompat.JetpackItems.idOf;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/**
 * Draws a Create Jetpack jetpack worn in the Jetpack slot on the wearer's back, where Create draws a backtank worn on
 * the chest. Create Jetpack flies it from any Curios slot by itself but only draws the chest one. The arm plates of
 * the chest version are left out, so a chestplate worn with it shows.
 */
final class AirJetpackRenderer implements ICurioRenderer {
    private static final AirJetpackRenderer INSTANCE = new AirJetpackRenderer();

    private AirJetpackRenderer() {}

    /** Called once from client setup, on the main thread. */
    static void register() {
        for (ResourceLocation id : AIR_JETPACKS) {
            BuiltInRegistries.ITEM.getOptional(id)
                    .ifPresent(item -> CuriosRendererRegistry.register(item, () -> INSTANCE));
        }
    }

    @Override
    public <T extends LivingEntity, M extends EntityModel<T>> void render(ItemStack stack, SlotContext slotContext,
            PoseStack ms, RenderLayerParent<T, M> parent, MultiBufferSource buffer, int light, float limbSwing,
            float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        LivingEntity entity = slotContext.entity();
        if (!(parent.getModel() instanceof HumanoidModel<?> humanoid) || entity.getPose() == Pose.SLEEPING
                || AIR_JETPACKS.contains(idOf(entity.getItemBySlot(EquipmentSlot.CHEST)))) {
            return;
        }
        ms.pushPose();
        humanoid.body.translateAndRotate(ms);
        // Where Create puts a worn backtank's block, facing backwards; the item renderer draws around the middle
        ms.translate(0, 2 / 16f, 0.5f);
        ms.mulPose(Axis.XP.rotationDegrees(180));
        ms.mulPose(Axis.YP.rotationDegrees(180));
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.NONE, light,
                OverlayTexture.NO_OVERLAY, ms, buffer, entity.level(), entity.getId());
        ms.popPose();
    }
}
