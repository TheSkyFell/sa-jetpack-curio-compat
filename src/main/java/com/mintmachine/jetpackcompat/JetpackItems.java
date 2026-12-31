package com.mintmachine.jetpackcompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

/**
 * Item ids and small helpers shared by the server and client halves. Ids are compared as {@link ResourceLocation}s
 * (the registry's own keys), so the per-tick checks don't build a string for every stack they look at.
 */
public final class JetpackItems {
    public static final Set<ResourceLocation> FUELING_TANKS = ids(
            "create_sa:small_fueling_tank", "create_sa:medium_fueling_tank", "create_sa:large_fueling_tank");
    public static final Set<ResourceLocation> FILLING_TANKS = ids(
            "create_sa:small_filling_tank", "create_sa:medium_filling_tank", "create_sa:large_filling_tank");
    public static final ResourceLocation CREATIVE_TANK = ResourceLocation.parse("create_sa:creative_filling_tank");
    /** Stuff 'N Additions' chestplate jetpacks, which this mod flies and draws from the Curios Jetpack slot. */
    public static final Set<ResourceLocation> SA_JETPACKS = ids(
            "create_sa:copper_jetpack_chestplate", "create_sa:andesite_jetpack_chestplate",
            "create_sa:brass_jetpack_chestplate", "create_sa:netherite_jetpack_chestplate");
    /** Create Jetpack's: they fly from the slot by themselves; this mod gives them the slot and draws them. */
    public static final Set<ResourceLocation> AIR_JETPACKS = ids(
            "create_jetpack:jetpack", "create_jetpack:netherite_jetpack");
    public static final ResourceLocation NJ_JETPACK = ResourceLocation.parse("create_nj:netherite_jetpack_chestplate");
    public static final ResourceLocation NJ_EXOSKELETON =
            ResourceLocation.parse("create_nj:netherite_exoskeleton_chestplate");

    public static final String BELT_SLOT = "belt";
    public static final String JETPACK_SLOT = "jetpack";

    private JetpackItems() {}

    private static Set<ResourceLocation> ids(String... ids) {
        ResourceLocation[] out = new ResourceLocation[ids.length];
        for (int i = 0; i < ids.length; i++) {
            out[i] = ResourceLocation.parse(ids[i]);
        }
        return Set.of(out);
    }

    /** The stack's item id; air's id for an empty or missing stack, which none of the sets above contain. */
    public static ResourceLocation idOf(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return BuiltInRegistries.ITEM.getDefaultKey();
        }
        return BuiltInRegistries.ITEM.getKey(stack.getItem());
    }

    public static boolean isTank(ResourceLocation id) {
        return FUELING_TANKS.contains(id) || FILLING_TANKS.contains(id) || CREATIVE_TANK.equals(id);
    }

    public static boolean isChestJetpack(ResourceLocation id) {
        return NJ_JETPACK.equals(id) || SA_JETPACKS.contains(id);
    }

    /** True if the chest armour slot holds a jetpack, which then flies instead of a Jetpack-slot one. */
    public static boolean chestHoldsJetpack(LivingEntity entity) {
        return isChestJetpack(idOf(entity.getItemBySlot(EquipmentSlot.CHEST)));
    }

    /** The non-empty stacks in one of the player's Curios slot types (empty if the slot type doesn't exist). */
    public static List<ItemStack> curioStacks(Player player, String slotId) {
        return curioStacks(CuriosApi.getCuriosInventory(player), slotId);
    }

    /** As {@link #curioStacks(Player, String)}, for a Curios inventory already looked up. */
    public static List<ItemStack> curioStacks(Optional<ICuriosItemHandler> curios, String slotId) {
        List<ItemStack> out = new ArrayList<>();
        curios.flatMap(inv -> inv.getStacksHandler(slotId))
                .ifPresent(handler -> {
                    IDynamicStackHandler stacks = handler.getStacks();
                    for (int i = 0; i < stacks.getSlots(); i++) {
                        ItemStack s = stacks.getStackInSlot(i);
                        if (!s.isEmpty()) {
                            out.add(s);
                        }
                    }
                });
        return out;
    }

    public static boolean getFlag(ItemStack stack, String key) {
        return customTag(stack).getBoolean(key);
    }

    public static void setFlag(ItemStack stack, String key, boolean value) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putBoolean(key, value));
    }

    public static double getNumber(ItemStack stack, String key) {
        return customTag(stack).getDouble(key);
    }

    public static void setNumber(ItemStack stack, String key, double value) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putDouble(key, value));
    }

    /**
     * The stack's custom data tag, for reading only: these reads run every tick, and copyTag() would copy the whole
     * tag each time to read one value. Writes go through CustomData.update, which copies.
     */
    @SuppressWarnings("deprecation")
    private static CompoundTag customTag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).getUnsafe();
    }
}
