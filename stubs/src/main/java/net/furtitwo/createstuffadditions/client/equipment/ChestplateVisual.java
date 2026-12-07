package net.furtitwo.createstuffadditions.client.equipment;

import java.util.function.Function;

import org.jetbrains.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Stub of Create: Stuff 'N Additions 2.1.5a. The real Frame record also has part() and angle(), which take Flywheel
 * and Catnip types; this mod doesn't call them.
 */
public record ChestplateVisual(Function<EntityModelSet, Parts> armorParts, @Nullable FirstPerson firstPerson,
        PartialRenderer back) {

    public record FirstPerson(Function<EntityModelSet, Parts> parts, ResourceLocation texture) {}

    public record Frame(LivingEntity entity, ItemStack stack, HumanoidModel<?> model, PoseStack ms, VertexConsumer vc,
            int light, float time, boolean flying, float spin) {}

    @FunctionalInterface
    public interface PartialRenderer {
        void render(Frame frame);
    }

    public record Parts(ModelPart body, ModelPart leftArm, ModelPart rightArm) {}
}
