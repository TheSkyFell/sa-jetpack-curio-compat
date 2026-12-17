package com.mintmachine.jetpackcompat.client;

import static com.mintmachine.jetpackcompat.JetpackItems.SA_JETPACKS;
import static com.mintmachine.jetpackcompat.JetpackItems.chestHoldsJetpack;

import com.mojang.blaze3d.vertex.PoseStack;

import io.wispforest.accessories.api.client.AccessoriesRendererRegistry;
import io.wispforest.accessories.api.client.AccessoryRenderer;
import io.wispforest.accessories.api.slot.SlotReference;
import net.furtitwo.createstuffadditions.client.equipment.ArmorModelCache;
import net.furtitwo.createstuffadditions.client.equipment.ChestplateVisual;
import net.furtitwo.createstuffadditions.client.equipment.ChestplateVisuals;
import net.furtitwo.createstuffadditions.client.equipment.FuelableChestplateLayer;
import net.furtitwo.createstuffadditions.item.armor.FuelableChestplateItem;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Draws a Stuff 'N Additions jetpack worn in the Jetpack slot as Create SA draws it in the chest slot: the armour
 * model (Create SA's own, from its cache) with the item's texture, then the propellers and cogs on the back, which
 * spin while flying. Nothing is drawn while the chest slot holds a jetpack: that one is worn and drawn instead, and
 * the Jetpack-slot one doesn't fly. Accessories' own render toggle for the slot hides it as usual.
 */
final class JetpackSlotRenderer implements AccessoryRenderer {
    private static final JetpackSlotRenderer INSTANCE = new JetpackSlotRenderer();

    private JetpackSlotRenderer() {}

    /** Called once from client setup, on the main thread. */
    static void register() {
        for (ResourceLocation id : SA_JETPACKS) {
            Item item = BuiltInRegistries.ITEM.getOptional(id).orElse(null);
            if (item instanceof FuelableChestplateItem) {
                AccessoriesRendererRegistry.registerRenderer(item, () -> INSTANCE);
            }
        }
    }

    @Override
    public <M extends LivingEntity> void render(ItemStack stack, SlotReference reference, PoseStack ms,
            EntityModel<M> model, MultiBufferSource buffer, int light, float limbSwing, float limbSwingAmount,
            float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        LivingEntity entity = reference.entity();
        if (!(model instanceof HumanoidModel<?> humanoid)
                || !(stack.getItem() instanceof FuelableChestplateItem item) || chestHoldsJetpack(entity)) {
            return;
        }
        ChestplateVisual visual = ChestplateVisuals.get(item);
        if (visual == null) {
            return;
        }

        HumanoidModel<LivingEntity> armor = ArmorModelCache.armor(item, visual);
        copyPose(humanoid, armor);
        boolean foil = stack.hasFoil();
        for (ArmorMaterial.Layer layer : item.getMaterial().value().layers()) {
            ResourceLocation texture = item.getArmorTexture(stack, entity, EquipmentSlot.CHEST, layer, false);
            if (texture == null) {
                texture = layer.texture(false);
            }
            // The glint goes on once, with the first layer, as the armour layer draws it
            armor.renderToBuffer(ms, ItemRenderer.getArmorFoilBuffer(buffer, RenderType.armorCutoutNoCull(texture),
                    foil), light, OverlayTexture.NO_OVERLAY, -1);
            foil = false;
        }

        if (entity.getPose() != Pose.SLEEPING) {
            FuelableChestplateLayer.renderBack(ms, buffer, light, entity, humanoid, stack, item, visual.back());
        }
    }

    /**
     * The wearer's pose onto the jetpack model, showing only the chest piece (body and arms), as NeoForge does
     * before the armour layer draws a custom armour model. The model is shared with that layer, which sets both again
     * before each of its own draws.
     */
    @SuppressWarnings("unchecked")
    private static void copyPose(HumanoidModel<?> from, HumanoidModel<LivingEntity> to) {
        ((HumanoidModel<LivingEntity>) from).copyPropertiesTo(to);
        to.setAllVisible(false);
        to.body.visible = true;
        to.leftArm.visible = true;
        to.rightArm.visible = true;
    }
}
