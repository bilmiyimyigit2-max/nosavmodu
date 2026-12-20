package com.nosavmodu;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.collection.DefaultedList;

import java.util.UUID;

public final class NoSavState {
    private static volatile boolean enabled = false;
    private static volatile UUID owner = null;

    private NoSavState() {}

    public static boolean toggle() {
        enabled = !enabled;
        return enabled;
    }

    public static void setOwner(UUID uuid) {
        owner = uuid;
    }

    // Highest Knockback level found on any item in the local player's inventory
    // (main inventory, hotbar, offhand). Returns 0 when the mod is off, when the
    // entity is not the local player, or when no inventory item has Knockback.
    // On a dedicated server the owner is never set, so this is always 0 there.
    public static int inventoryKnockbackLevel(LivingEntity entity) {
        UUID current = owner;
        if (!enabled || current == null) {
            return 0;
        }
        if (!(entity instanceof ServerPlayerEntity)) {
            return 0;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) entity;
        if (!current.equals(player.getUuid())) {
            return 0;
        }
        return Math.max(maxLevel(player.getInventory().main), maxLevel(player.getInventory().offHand));
    }

    private static int maxLevel(DefaultedList<ItemStack> stacks) {
        int best = 0;
        for (ItemStack stack : stacks) {
            if (stack.isEmpty()) {
                continue;
            }
            best = Math.max(best, EnchantmentHelper.getLevel(Enchantments.KNOCKBACK, stack));
        }
        return best;
    }
}
