package com.mintmachine.jetpackcompat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.invoke.MethodHandle;

import org.junit.jupiter.api.Test;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** The reflective call into Create SA's protected flight method, against stand-in classes of the same shape. */
class BodyJetpackFlightTest {
    /** Shaped like Create SA's FuelableChestplateItem: declares the method, abstract and protected. */
    abstract static class Chestplate {
        protected abstract void tickWorn(ItemStack stack, Level level, Player player);
    }

    /** Shaped like a jetpack item: implements it. */
    static final class Jetpack extends Chestplate {
        int ticks;

        @Override
        protected void tickWorn(ItemStack stack, Level level, Player player) {
            ticks++;
        }
    }

    static final class NotAChestplate {
        protected void tickWorn(ItemStack stack) {}
    }

    @Test
    void callsTheJetpacksOwnMethodThroughTheDeclaringClass() throws Throwable {
        MethodHandle tickWorn = BodyJetpackFlight.findTickWorn(Chestplate.class);
        Jetpack jetpack = new Jetpack();
        tickWorn.invoke(jetpack, null, null, null);
        tickWorn.invoke(jetpack, null, null, null);
        assertEquals(2, jetpack.ticks);
    }

    @Test
    void failsLoudlyWhenTheMethodIsGone() {
        assertThrows(NoSuchMethodException.class, () -> BodyJetpackFlight.findTickWorn(NotAChestplate.class));
    }
}
