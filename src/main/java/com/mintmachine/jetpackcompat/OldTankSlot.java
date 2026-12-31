package com.mintmachine.jetpackcompat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.LevelResource;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * Up to 1.3.0 this mod added a Tank slot. Accessories silently drops what a player wore in a slot that no longer
 * exists, so at login this reads the player's save as it was before loading and gives back what the Tank slot held.
 * The next save has no Tank slot in it, so it happens once. (Curios alone hands such items back by itself.)
 */
final class OldTankSlot {
    private static final String SLOT = "tank";

    private OldTankSlot() {}

    static void giveBack(ServerPlayer player) {
        boolean slotExists = CuriosApi.getCuriosInventory(player)
                .flatMap(inventory -> inventory.getStacksHandler(SLOT)).isPresent();
        if (slotExists) {
            return; // another mod or a datapack adds one
        }
        List<ItemStack> held = heldIn(savedData(player), player.registryAccess());
        if (held.isEmpty()) {
            return;
        }
        JetpackCurioCompat.LOG.info("Gave {} back what was in the old Tank slot: {}",
                player.getGameProfile().getName(), held);
        held.forEach(player.getInventory()::placeItemBackInInventory);
        player.sendSystemMessage(Component.translatable("message.sa_jetpack_curio_compat.tank_slot_gone"));
    }

    /** The player's data on disk. The owner of a single-player world is kept in the world's own file. */
    private static CompoundTag savedData(ServerPlayer player) {
        MinecraftServer server = player.server;
        if (server.isSingleplayerOwner(player.getGameProfile())) {
            CompoundTag owner = server.getWorldData().getLoadedPlayerTag();
            if (owner != null) {
                return owner;
            }
        }
        Path file = server.getWorldPath(LevelResource.PLAYER_DATA_DIR).resolve(player.getStringUUID() + ".dat");
        if (!Files.isRegularFile(file)) {
            return new CompoundTag();
        }
        try {
            return NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap());
        } catch (IOException e) {
            JetpackCurioCompat.LOG.error("Could not look for tanks in the old Tank slot in {}", file, e);
            return new CompoundTag();
        }
    }

    static List<ItemStack> heldIn(CompoundTag playerData, HolderLookup.Provider registries) {
        CompoundTag slot = playerData.getCompound("neoforge:attachments")
                .getCompound("accessories:inventory_holder")
                .getCompound("accessories_containers")
                .getCompound(SLOT);
        List<ItemStack> out = new ArrayList<>();
        for (String list : new String[] {"items", "cosmetics"}) {
            ListTag items = slot.getList(list, Tag.TAG_COMPOUND);
            for (int i = 0; i < items.size(); i++) {
                ItemStack.parse(registries, items.getCompound(i)).filter(s -> !s.isEmpty()).ifPresent(out::add);
            }
        }
        return out;
    }
}
