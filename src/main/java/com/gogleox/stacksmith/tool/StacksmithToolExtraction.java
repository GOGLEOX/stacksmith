package com.gogleox.stacksmith.tool;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class StacksmithToolExtraction {
    private StacksmithToolExtraction() {
    }

    public static ItemStack extractSingleToolFromMainHand(final Player player) {
        return extractSingleMatchingTool(player, InteractionHand.MAIN_HAND, player.getMainHandItem());
    }

    public static ItemStack extractSingleMatchingTool(
        final Player player,
        final InteractionHand hand,
        final ItemStack expectedStack
    ) {
        if (player.level().isClientSide()) {
            return expectedStack;
        }

        ItemStack handStack = player.getItemInHand(hand);
        if (handStack != expectedStack) {
            return expectedStack;
        }

        Inventory inventory = player.getInventory();
        int selectedSlot = hand == InteractionHand.MAIN_HAND ? inventory.selected : -1;
        ItemStack selectedStack = handStack;

        if (!shouldExtract(selectedStack)) {
            return selectedStack;
        }

        ItemStack extractedTool = selectedStack.copy();
        extractedTool.setCount(1);

        ItemStack remainingStack = selectedStack.copy();
        remainingStack.shrink(1);

        if (hand == InteractionHand.MAIN_HAND) {
            inventory.setItem(selectedSlot, extractedTool);
        } else {
            player.setItemInHand(hand, extractedTool);
        }

        moveRemainingStack(player, inventory, selectedSlot, remainingStack);
        inventory.setChanged();

        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.containerMenu.broadcastChanges();
        }

        return extractedTool;
    }

    private static boolean shouldExtract(final ItemStack stack) {
        return !stack.isEmpty() && stack.getCount() > 1 && StacksmithToolRules.isSupportedTool(stack);
    }

    private static void moveRemainingStack(
        final Player player,
        final Inventory inventory,
        final int selectedSlot,
        final ItemStack remainingStack
    ) {
        if (remainingStack.isEmpty()) {
            return;
        }

        mergeIntoExistingStacks(inventory, selectedSlot, remainingStack);
        fillEmptySlots(inventory, selectedSlot, remainingStack);

        if (!remainingStack.isEmpty()) {
            player.drop(remainingStack, false);
            remainingStack.setCount(0);
        }
    }

    private static void mergeIntoExistingStacks(final Inventory inventory, final int selectedSlot, final ItemStack remainingStack) {
        for (int slot = 0; slot < inventory.items.size() && !remainingStack.isEmpty(); slot++) {
            if (slot == selectedSlot) {
                continue;
            }

            ItemStack slotStack = inventory.items.get(slot);
            if (slotStack.isEmpty() || !StacksmithToolRules.canStackTogether(slotStack, remainingStack)) {
                continue;
            }

            int maxStackSize = StacksmithToolRules.getConfiguredMaxStackSize(slotStack);
            int transferable = Math.min(remainingStack.getCount(), maxStackSize - slotStack.getCount());
            if (transferable <= 0) {
                continue;
            }

            slotStack.grow(transferable);
            remainingStack.shrink(transferable);
        }
    }

    private static void fillEmptySlots(final Inventory inventory, final int selectedSlot, final ItemStack remainingStack) {
        int maxStackSize = StacksmithToolRules.getConfiguredMaxStackSize(remainingStack);

        for (int slot = 0; slot < inventory.items.size() && !remainingStack.isEmpty(); slot++) {
            if ((selectedSlot >= 0 && slot == selectedSlot) || !inventory.items.get(slot).isEmpty()) {
                continue;
            }

            ItemStack movedStack = remainingStack.copy();
            movedStack.setCount(Math.min(remainingStack.getCount(), maxStackSize));
            inventory.setItem(slot, movedStack);
            remainingStack.shrink(movedStack.getCount());
        }
    }
}
