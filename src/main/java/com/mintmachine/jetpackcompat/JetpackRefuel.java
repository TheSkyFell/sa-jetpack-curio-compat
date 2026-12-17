package com.mintmachine.jetpackcompat;

import static com.mintmachine.jetpackcompat.JetpackItems.BELT_SLOT;
import static com.mintmachine.jetpackcompat.JetpackItems.CREATIVE_TANK;
import static com.mintmachine.jetpackcompat.JetpackItems.FILLING_TANKS;
import static com.mintmachine.jetpackcompat.JetpackItems.FUELING_TANKS;
import static com.mintmachine.jetpackcompat.JetpackItems.JETPACK_SLOT;
import static com.mintmachine.jetpackcompat.JetpackItems.NJ_EXOSKELETON;
import static com.mintmachine.jetpackcompat.JetpackItems.NJ_JETPACK;
import static com.mintmachine.jetpackcompat.JetpackItems.TANK_SLOT;
import static com.mintmachine.jetpackcompat.JetpackItems.accessoryStacks;
import static com.mintmachine.jetpackcompat.JetpackItems.getNumber;
import static com.mintmachine.jetpackcompat.JetpackItems.idOf;
import static com.mintmachine.jetpackcompat.JetpackItems.isChestJetpack;
import static com.mintmachine.jetpackcompat.JetpackItems.isTank;
import static com.mintmachine.jetpackcompat.JetpackItems.setNumber;

import java.util.ArrayList;
import java.util.List;

import io.wispforest.accessories.api.AccessoriesCapability;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

/**
 * Server side, every player tick: create_nj's Netherite Jetpack and Exoskeleton refuel from Stuff 'N Additions
 * tanks, and a Jetpack-slot Netherite Jetpack flies. (Stuff 'N Additions' own jetpacks need no refuelling here: from
 * create_sa 2.1.5 its tanks fill any jetpack in the chest or a Curios slot themselves, from the inventory or any
 * Curios slot, and with the Accessories Compatibility Layer every Accessories slot counts as a Curios slot.)
 */
final class JetpackRefuel {
    static final int NJ_MAX = 6400;          // create_nj's tagFuel/tagWater capacity
    static final double MB_PER_UNIT = 10;    // 1 old tagStock point
    static final int STEP_MB = 10;           // per tank per tick
    static final int CREATIVE_NJ_UNITS = 64; // like create_nj's own creative tank code
    static final int MAIN_INVENTORY = 36;
    /** The two numbers create_nj keeps on its jetpack and exoskeleton. */
    private static final String[] NJ_KEYS = {"tagFuel", "tagWater"};

    private JetpackRefuel() {}

    static void tick(ServerPlayer player) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        ResourceLocation chestId = idOf(chest);
        // Looked up once for the three slot types read below
        AccessoriesCapability accessories = AccessoriesCapability.get(player);
        ItemStack slotNj = null;
        for (ItemStack s : accessoryStacks(accessories, JETPACK_SLOT)) {
            if (NJ_JETPACK.equals(idOf(s))) {
                slotNj = s;
                break;
            }
        }
        boolean chestNj = NJ_JETPACK.equals(chestId) || NJ_EXOSKELETON.equals(chestId);
        if (!chestNj && slotNj == null) {
            return;
        }

        List<ItemStack> njTanks = new ArrayList<>();
        for (int i = 0; i < MAIN_INVENTORY; i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (isTank(idOf(s))) {
                njTanks.add(s);
            }
        }
        njTanks.addAll(tanksIn(accessoryStacks(accessories, BELT_SLOT)));
        njTanks.addAll(tanksIn(accessoryStacks(accessories, TANK_SLOT)));
        if (chestNj) {
            refuelNj(chest, njTanks);
        }
        if (slotNj != null) {
            refuelNj(slotNj, njTanks);
        }

        if (slotNj != null && !isChestJetpack(chestId) && JetpackCurioCompat.createNjLoaded) {
            NjFlight.tick(player, slotNj, JetpackCurioCompat.isFlying(player));
        }
    }

    private static List<ItemStack> tanksIn(List<ItemStack> stacks) {
        List<ItemStack> out = new ArrayList<>();
        for (ItemStack s : stacks) {
            if (isTank(idOf(s))) {
                out.add(s);
            }
        }
        return out;
    }

    private static IFluidHandlerItem fluidHandler(ItemStack stack) {
        return stack.getCapability(Capabilities.FluidHandler.ITEM);
    }

    /** Up to {@code mb} of the tank's own fluid, if that fluid is {@code fluid}; else null. */
    private static FluidStack offer(IFluidHandler handler, Fluid fluid, int mb) {
        if (handler.getTanks() < 1) {
            return null;
        }
        FluidStack inTank = handler.getFluidInTank(0);
        if (inTank.isEmpty() || !inTank.getFluid().isSame(fluid)) {
            return null;
        }
        return inTank.copyWithAmount(Math.min(mb, inTank.getAmount()));
    }

    /** Drains up to {@code mb} of {@code fluid} from a tank; returns the amount drained. */
    private static int drainTank(ItemStack tank, Fluid fluid, int mb) {
        IFluidHandlerItem h = fluidHandler(tank);
        if (h == null) {
            return 0;
        }
        FluidStack req = offer(h, fluid, mb);
        if (req == null) {
            return 0;
        }
        FluidStack got = h.drain(req, IFluidHandler.FluidAction.EXECUTE);
        return got.isEmpty() ? 0 : got.getAmount();
    }

    // --- Netherite Jetpack / Exoskeleton: tank fluid -> tagFuel / tagWater ----------------------------------

    /** Like create_nj's own refuel: past 6399 counts as full. */
    private static double njClamp(double value) {
        return value > NJ_MAX - 1 ? NJ_MAX : value;
    }

    private static void refuelNj(ItemStack item, List<ItemStack> tanks) {
        for (ItemStack tank : tanks) {
            ResourceLocation id = idOf(tank);
            if (CREATIVE_TANK.equals(id)) {
                for (String key : NJ_KEYS) {
                    double have = getNumber(item, key);
                    if (have < NJ_MAX - 1) {
                        setNumber(item, key, njClamp(have + CREATIVE_NJ_UNITS));
                    }
                }
                continue;
            }
            boolean fueling = FUELING_TANKS.contains(id);
            if (!fueling && !FILLING_TANKS.contains(id)) {
                continue;
            }
            String key = fueling ? "tagFuel" : "tagWater";
            double cur = getNumber(item, key);
            if (cur >= NJ_MAX - 1) {
                continue; // full, as create_nj counts it
            }
            int want = (int) Math.min(STEP_MB, Math.ceil((NJ_MAX - cur) * MB_PER_UNIT));
            int got = drainTank(tank, fueling ? Fluids.LAVA : Fluids.WATER, want);
            if (got > 0) {
                setNumber(item, key, njClamp(cur + got / MB_PER_UNIT));
            }
        }
    }
}
