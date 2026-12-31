package com.mintmachine.jetpackcompat;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Curios support for the jetpacks of Create Stuff 'N Additions (create_sa, 2.1.5 or later) and Create Stuff &amp;
 * Netherite Additions (create_nj), in place of Create SA Curios Jetpacks, which create_sa 2.1.5 broke:
 * <ol>
 * <li>Every jetpack goes in the Curios Jetpack slot (1 slot): Stuff 'N Additions' copper, andesite, brass and netherite
 * jetpacks, its Curios Jetpack (moved there from the Back slot), the Netherite Jetpack and Create Jetpack's two. The
 * data files set the slot and item tags.</li>
 * <li>The Stuff 'N Additions jetpacks fly ({@link JetpackSlotFlight}) and are drawn (client) from the Jetpack slot, and
 * give their armour while the chest slot is empty ({@link JetpackSlotArmor}).</li>
 * <li>The Netherite Jetpack and Netherite Exoskeleton refuel from Stuff 'N Additions' tanks in the inventory or
 * the Belt slot. create_nj reads the tanks' old "tagStock" number, which create_sa no longer uses
 * (since 2.1.4b), so without this they never refuel.</li>
 * <li>The Netherite Jetpack flies from the Curios Jetpack slot.</li>
 * <li>Create Jetpack's jetpacks, which fly from the slot by themselves, are drawn on the back (client).</li>
 * </ol>
 * With Accessories and the Accessories Compatibility Layer, the slot is an Accessories slot: the layer turns the Curios
 * slot, tag, item tick and renderer into Accessories ones, and the mod's own Accessories slot files give it its size,
 * icon and group. Without Accessories those files are ignored. (Up to 1.3.0 the mod also added a Tank slot;
 * {@link OldTankSlot} hands back what was in it.)
 */
@Mod(JetpackCurioCompat.MOD_ID)
public final class JetpackCurioCompat {
    public static final String MOD_ID = "sa_jetpack_curio_compat";
    static final Logger LOG = LogUtils.getLogger();

    /** Players holding create_nj's fly key while wearing a Jetpack-slot Netherite Jetpack (server side). */
    private static final Set<UUID> FLYING = ConcurrentHashMap.newKeySet();

    static boolean createNjLoaded;
    /** Create SA Curios Jetpacks adds its own Jetpack-slot armour; with it installed, this mod adds none. */
    private static boolean slotArmor;

    public JetpackCurioCompat(IEventBus modBus) {
        createNjLoaded = ModList.get().isLoaded("create_nj");
        slotArmor = !ModList.get().isLoaded("create_sa_curios_jetpacks");
        if (!slotArmor) {
            LOG.warn("Create SA Curios Jetpacks is installed. It doesn't work with Create SA 2.1.5, and this mod now "
                    + "does its job: remove it.");
        }
        modBus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(JetpackSlotFlight::register));
        modBus.addListener(JetpackCurioCompat::registerPayloads);
        NeoForge.EVENT_BUS.addListener(JetpackCurioCompat::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(JetpackCurioCompat::onLoggedIn);
        NeoForge.EVENT_BUS.addListener(JetpackCurioCompat::onLoggedOut);
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(NjFlyPayload.TYPE, NjFlyPayload.STREAM_CODEC, (payload, context) -> {
            UUID id = context.player().getUUID();
            if (payload.down()) {
                FLYING.add(id);
            } else {
                FLYING.remove(id);
            }
        });
    }

    static boolean isFlying(ServerPlayer player) {
        return FLYING.contains(player.getUUID());
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            JetpackRefuel.tick(player);
            if (slotArmor) {
                JetpackSlotArmor.tick(player);
            }
        }
    }

    // A key held at logout must not leave the jetpack thrusting on the next login
    private static void onLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        FLYING.remove(event.getEntity().getUUID());
        if (event.getEntity() instanceof ServerPlayer player) {
            OldTankSlot.giveBack(player);
        }
    }

    private static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        FLYING.remove(event.getEntity().getUUID());
    }
}
