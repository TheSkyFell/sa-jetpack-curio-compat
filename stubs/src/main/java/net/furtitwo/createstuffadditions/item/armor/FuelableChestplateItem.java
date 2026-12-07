package net.furtitwo.createstuffadditions.item.armor;

import net.furtitwo.createstuffadditions.fuel.FuelType;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Stub of Create: Stuff 'N Additions 2.1.5a: the members this mod uses. The real class also implements
 * {@code FuelableItem}. Every jetpack and exoskeleton chestplate extends it.
 */
public abstract class FuelableChestplateItem extends ArmorItem {
    protected FuelableChestplateItem(Holder<ArmorMaterial> material, Item.Properties properties, FuelType fuelType,
            String descKey, boolean piglinNeutral) {
        super(material, ArmorItem.Type.CHESTPLATE, properties);
        throw new AssertionError("stub");
    }

    public FuelType getFuelType() {
        throw new AssertionError("stub");
    }

    public boolean hasFuel(ItemStack stack) {
        throw new AssertionError("stub");
    }

    /** Flight, fuel use, particles and sound; the real inventoryTick calls it only for the chest armour slot. */
    protected abstract void tickWorn(ItemStack stack, Level level, Player player);
}
