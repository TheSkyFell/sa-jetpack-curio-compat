package top.theillusivec4.curios.api.type.capability;

import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;

/**
 * Stub of Curios 9.6.1+1.21.1: the one method this mod overrides. Every method of the real interface is a default
 * method.
 */
public interface ICurioItem {
    /** Called every tick, on both sides, for each equipped (non-cosmetic) stack of the item. */
    default void curioTick(SlotContext slotContext, ItemStack stack) {
        throw new AssertionError("stub");
    }
}
