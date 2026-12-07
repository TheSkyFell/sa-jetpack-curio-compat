package net.furtitwo.createstuffadditions.client.equipment;

import com.mojang.blaze3d.vertex.PoseStack;

import net.furtitwo.createstuffadditions.item.armor.FuelableChestplateItem;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Stub of Create: Stuff 'N Additions 2.1.5a. */
public class FuelableChestplateLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    public FuelableChestplateLayer(RenderLayerParent<T, M> parent) {
        super(parent);
        throw new AssertionError("stub");
    }

    @Override
    public void render(PoseStack ms, MultiBufferSource buffer, int light, T entity, float limbSwing,
            float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        throw new AssertionError("stub");
    }

    /** Draws the moving parts (propellers, cogs) on the wearer's back, spinning when flying. */
    public static void renderBack(PoseStack ms, MultiBufferSource buffer, int light, LivingEntity entity,
            HumanoidModel<?> model, ItemStack stack, FuelableChestplateItem item,
            ChestplateVisual.PartialRenderer back) {
        throw new AssertionError("stub");
    }
}
