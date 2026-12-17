package com.mintmachine.jetpackcompat;

import static com.mintmachine.jetpackcompat.JetpackItems.JETPACK_SLOT;
import static com.mintmachine.jetpackcompat.JetpackItems.SA_JETPACKS;
import static com.mintmachine.jetpackcompat.JetpackItems.chestHoldsJetpack;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;

import io.wispforest.accessories.api.AccessoriesAPI;
import io.wispforest.accessories.api.Accessory;
import io.wispforest.accessories.api.slot.SlotReference;
import net.furtitwo.createstuffadditions.item.armor.FuelableChestplateItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Flies Stuff 'N Additions' copper, andesite, brass and netherite jetpacks from the Accessories Jetpack slot.
 *
 * <p>Create SA 2.1.5 runs a jetpack's flight (hover, glide, swim, height limit, fuel use, particles, sound) in
 * {@code FuelableChestplateItem.tickWorn}, which its own item tick calls only for the chest armour slot. This gives
 * those four items an Accessories tick that calls the same method for the Jetpack slot, so they fly exactly as they do
 * from the chest. The fly key needs nothing extra: Create SA already switches flight on when any Curios slot holds an
 * item tagged {@code create_sa:jetpack}, and the Accessories Compatibility Layer shows every Accessories slot to
 * Curios. Create SA's own Curios Jetpack ({@code create_sa:curios_jetpack}) is left to Create SA, which ticks it in
 * whichever slot it's in.
 *
 * <p>Accessories ticks on both sides. The local player's client has to run the flight too (movement is client-side),
 * but other players' copies don't: their fly flag isn't sent to this client, so running it would only switch the
 * jetpack's propellers off in the copy the server keeps sending.
 */
final class JetpackSlotFlight implements Accessory {
    private final MethodHandle tickWorn;

    private JetpackSlotFlight(MethodHandle tickWorn) {
        this.tickWorn = tickWorn;
    }

    /** Called once from common setup, on the main thread. */
    static void register() {
        MethodHandle tickWorn;
        try {
            tickWorn = findTickWorn(FuelableChestplateItem.class);
        } catch (ReflectiveOperationException | RuntimeException e) {
            JetpackCurioCompat.LOG.error("Create SA's jetpack flight method wasn't found, so jetpacks won't fly from "
                    + "the Jetpack slot. This version is made for Create SA 2.1.5.", e);
            return;
        }
        JetpackSlotFlight accessory = new JetpackSlotFlight(tickWorn);
        for (ResourceLocation id : SA_JETPACKS) {
            Item item = BuiltInRegistries.ITEM.getOptional(id).orElse(null);
            if (item instanceof FuelableChestplateItem) {
                AccessoriesAPI.registerAccessory(item, accessory);
            } else {
                JetpackCurioCompat.LOG.warn("{} isn't a Create SA jetpack in this version; it won't fly from the "
                        + "Jetpack slot", id);
            }
        }
    }

    /**
     * {@code tickWorn(ItemStack, Level, Player)} declared on {@code owner}, made callable from here. It's protected;
     * Create SA's jar has no module descriptor, so its packages are open and reflection may reach it.
     */
    static MethodHandle findTickWorn(Class<?> owner) throws ReflectiveOperationException {
        Method method = owner.getDeclaredMethod("tickWorn", ItemStack.class, Level.class, Player.class);
        method.setAccessible(true);
        return MethodHandles.lookup().unreflect(method);
    }

    @Override
    public void tick(ItemStack stack, SlotReference reference) {
        if (!JETPACK_SLOT.equals(reference.slotName()) || !(reference.entity() instanceof Player player)) {
            return;
        }
        Level level = player.level();
        if (level.isClientSide() && !player.isLocalPlayer()) {
            return;
        }
        if (chestHoldsJetpack(player) || !(stack.getItem() instanceof FuelableChestplateItem item)) {
            return;
        }
        try {
            tickWorn.invoke(item, stack, level, player);
        } catch (RuntimeException | Error e) {
            throw e;
        } catch (Throwable t) {
            throw new IllegalStateException(t);
        }
    }
}
