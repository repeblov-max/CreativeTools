package com.arash.creativetools.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** All inventory manipulations used by the mod. Creative mode only. */
public final class InventoryOps {
    private InventoryOps() {
    }

    private static final int INVENTORY_SIZE = 36;

    /** Writes a stack into a creative-mode slot, keeping client and server in sync. */
    public static void setCreativeSlot(LocalPlayer player, int slot, ItemStack stack) {
        if (slot < 0 || slot >= INVENTORY_SIZE) {
            return;
        }
        player.getInventory().setItem(slot, stack.copy());
        Minecraft.getInstance().gameMode.handleCreativeModeItemAdd(stack, slot);
    }

    /** @return index of the first empty slot in the player inventory, or -1 if full. */
    public static int firstFreeSlot(Inventory inventory) {
        for (int i = 0; i < INVENTORY_SIZE; i++) {
            if (inventory.getItem(i).isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    /** Places a copy of the dragged stack into the chosen slot. */
    public static void duplicateInto(LocalPlayer player, int slot, ItemStack source) {
        ItemStack copy = source.copy();
        ItemStack existing = player.getInventory().getItem(slot);

        if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(existing, copy)) {
            int room = existing.getMaxStackSize() - existing.getCount();
            if (room <= 0) {
                player.sendSystemMessage(Component.translatable("message.creativetools.no_space"));
                return;
            }
            ItemStack merged = existing.copy();
            merged.setCount(existing.getCount() + Math.min(room, copy.getCount()));
            setCreativeSlot(player, slot, merged);
            return;
        }

        if (!existing.isEmpty()) {
            player.sendSystemMessage(Component.translatable("message.creativetools.slot_busy"));
            return;
        }

        setCreativeSlot(player, slot, copy);
    }

    /** Groups equal stacks together, sorts them by category and packs them back. */
    public static void sortInventory(LocalPlayer player) {
        Inventory inventory = player.getInventory();
        List<ItemStack> groups = new ArrayList<>();

        for (int i = 0; i < INVENTORY_SIZE; i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            boolean merged = false;
            for (ItemStack group : groups) {
                if (ItemStack.isSameItemSameComponents(group, stack)) {
                    group.setCount(group.getCount() + stack.getCount());
                    merged = true;
                    break;
                }
            }
            if (!merged) {
                groups.add(stack.copy());
            }
        }

        groups.sort(Comparator
                .comparingInt((ItemStack stack) -> categoryRank(stack.getItem()))
                .thenComparing(stack -> itemPath(stack.getItem())));

        List<ItemStack> packed = new ArrayList<>();
        for (ItemStack group : groups) {
            int remaining = group.getCount();
            int max = Math.max(1, group.getMaxStackSize());
            while (remaining > 0) {
                int count = Math.min(remaining, max);
                ItemStack part = group.copy();
                part.setCount(count);
                packed.add(part);
                remaining -= count;
            }
        }

        for (int i = 0; i < INVENTORY_SIZE; i++) {
            ItemStack target = i < packed.size() ? packed.get(i) : ItemStack.EMPTY;
            setCreativeSlot(player, i, target);
        }
    }

    /** Clears the main inventory and hotbar (armour and off-hand are left alone). */
    public static void clearInventory(LocalPlayer player) {
        for (int i = 0; i < INVENTORY_SIZE; i++) {
            setCreativeSlot(player, i, ItemStack.EMPTY);
        }
    }

    private static String itemPath(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).getPath();
    }

    private static int categoryRank(Item item) {
        if (item instanceof BlockItem) {
            return 0;
        }
        if (item instanceof ArmorItem) {
            return 1;
        }
        String path = itemPath(item);
        if (containsAny(path, "sword", "pickaxe", "axe", "shovel", "hoe", "shears",
                "bow", "crossbow", "trident", "mace", "shield", "tool")) {
            return 2;
        }
        if (containsAny(path, "redstone", "repeater", "comparator", "piston", "lever",
                "button", "observer", "dispenser", "dropper", "hopper", "target")) {
            return 3;
        }
        if (containsAny(path, "food", "apple", "bread", "meat", "beef", "pork", "chicken",
                "fish", "carrot", "potato", "soup", "stew", "cake", "cookie", "melon", "egg")) {
            return 4;
        }
        return 5;
    }

    private static boolean containsAny(String value, String... needles) {
        for (String needle : needles) {
            if (value.contains(needle)) {
                return true;
            }
        }
        return false;
    }
}
