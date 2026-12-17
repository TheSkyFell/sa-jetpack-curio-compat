package io.wispforest.accessories.api;

import io.wispforest.accessories.api.slot.SlotReference;
import net.minecraft.world.item.ItemStack;

/** Stub of Accessories 1.1.0-beta.54+1.21.1 (only what this mod uses). */
public interface Accessory {
    default void tick(ItemStack stack, SlotReference reference) {
        throw new AssertionError("stub");
    }
}
