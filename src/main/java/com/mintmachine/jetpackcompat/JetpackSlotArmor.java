package com.mintmachine.jetpackcompat;

import static com.mintmachine.jetpackcompat.JetpackItems.JETPACK_SLOT;
import static com.mintmachine.jetpackcompat.JetpackItems.SA_JETPACKS;
import static com.mintmachine.jetpackcompat.JetpackItems.accessoryStacks;
import static com.mintmachine.jetpackcompat.JetpackItems.idOf;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * A Stuff 'N Additions jetpack in the Jetpack slot gives its chestplate armour, toughness and knockback resistance
 * while the chest armour slot is empty, as Create SA Curios Jetpacks did with its default settings. With a chestplate
 * on, it gives none, so it can't be stacked on top of one. Enchantments on the Jetpack-slot jetpack don't apply.
 * Server side; the attributes reach the client by the usual attribute sync. (Accessories doesn't apply an item's own
 * armour modifiers in its slots, so these are the only ones.) The modifier ids keep their 1.1.0 names.
 */
final class JetpackSlotArmor {
    static final ResourceLocation ARMOR_ID = id("body_jetpack_armor");
    static final ResourceLocation TOUGHNESS_ID = id("body_jetpack_armor_toughness");
    static final ResourceLocation KNOCKBACK_ID = id("body_jetpack_knockback_resistance");

    private JetpackSlotArmor() {}

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(JetpackCurioCompat.MOD_ID, path);
    }

    static void tick(Player player) {
        double armor = 0;
        double toughness = 0;
        double knockback = 0;
        ItemStack jetpack = player.getItemBySlot(EquipmentSlot.CHEST).isEmpty() ? slotJetpack(player) : null;
        if (jetpack != null) {
            Totals totals = new Totals();
            jetpack.getAttributeModifiers().forEach(EquipmentSlot.CHEST, totals::add);
            armor = totals.armor;
            toughness = totals.toughness;
            knockback = totals.knockback;
        }
        set(player, Attributes.ARMOR, ARMOR_ID, armor);
        set(player, Attributes.ARMOR_TOUGHNESS, TOUGHNESS_ID, toughness);
        set(player, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_ID, knockback);
    }

    private static ItemStack slotJetpack(Player player) {
        for (ItemStack s : accessoryStacks(player, JETPACK_SLOT)) {
            if (SA_JETPACKS.contains(idOf(s))) {
                return s;
            }
        }
        return null;
    }

    /** Adds, changes or removes our modifier; leaves it alone when it already has this amount (no resync). */
    private static void set(Player player, Holder<Attribute> attribute, ResourceLocation id, double amount) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        AttributeModifier current = instance.getModifier(id);
        if (amount == 0) {
            if (current != null) {
                instance.removeModifier(id);
            }
            return;
        }
        if (current == null || current.amount() != amount) {
            instance.addOrUpdateTransientModifier(
                    new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    /** The jetpack's flat armour, toughness and knockback resistance for the chest slot. */
    private static final class Totals {
        double armor;
        double toughness;
        double knockback;

        void add(Holder<Attribute> attribute, AttributeModifier modifier) {
            if (modifier.operation() != AttributeModifier.Operation.ADD_VALUE) {
                return;
            }
            Attribute a = attribute.value();
            if (a == Attributes.ARMOR.value()) {
                armor += modifier.amount();
            } else if (a == Attributes.ARMOR_TOUGHNESS.value()) {
                toughness += modifier.amount();
            } else if (a == Attributes.KNOCKBACK_RESISTANCE.value()) {
                knockback += modifier.amount();
            }
        }
    }
}
