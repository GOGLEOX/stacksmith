package com.gogleox.stacksmith.tool;

import com.gogleox.stacksmith.StacksmithMod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.FakePlayer;

public final class StacksmithToolSplitter {
    private StacksmithToolSplitter() {
    }

    /**
     * Leaves one tool in the player's hand and puts the rest away. The held ItemStack object itself is kept,
     * because the code that is using the tool still holds a reference to it.
     */
    public static void splitHeldStack(final ServerPlayer player, final ItemStack stack) {
        // Machines often read back only the tool they gave their fake player, so moving the rest would lose it.
        if (stack.getCount() <= 1 || player instanceof FakePlayer || player.getAbilities().instabuild) {
            return;
        }

        if (stack != player.getMainHandItem() && stack != player.getOffhandItem()) {
            return;
        }

        if (!StacksmithToolRules.isSupportedTool(stack)) {
            return;
        }

        ItemStack rest = stack.split(stack.getCount() - 1);
        StacksmithMod.debug("Split one {} off a stack, {} put away", stack.getItem(), rest.getCount());
        Inventory inventory = player.getInventory();
        mergeIntoExistingStacks(inventory, stack, rest);
        fillEmptySlots(inventory, rest);
        inventory.setChanged();

        if (!rest.isEmpty()) {
            dropRest(player, rest);
        }
    }

    /**
     * Machines and mobs use a stack without splitting it, so every tool in it takes the same wear. Dividing the
     * wear by the stack size makes a stack last exactly as long, on average, as its tools would one by one.
     */
    public static int shareWear(final ItemStack stack, final int amount, final RandomSource random) {
        int count = stack.getCount();
        if (amount <= 0 || count <= 1 || !StacksmithToolRules.isSupportedTool(stack)) {
            return amount;
        }

        return amount / count + (random.nextInt(count) < amount % count ? 1 : 0);
    }

    public static void splitModdedTool(final Player player, final ItemStack stack) {
        if (player instanceof ServerPlayer serverPlayer && stack.getCount() > 1) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
            if (!ResourceLocation.DEFAULT_NAMESPACE.equals(id.getNamespace())) {
                splitHeldStack(serverPlayer, stack);
            }
        }
    }

    private static void mergeIntoExistingStacks(final Inventory inventory, final ItemStack held, final ItemStack rest) {
        for (int slot = 0; slot < inventory.items.size() && !rest.isEmpty(); slot++) {
            ItemStack slotStack = inventory.items.get(slot);
            if (slotStack == held || !StacksmithToolRules.canStackTogether(slotStack, rest)) {
                continue;
            }

            int space = StacksmithToolRules.getConfiguredMaxStackSize(slotStack) - slotStack.getCount();
            if (space > 0) {
                slotStack.grow(rest.split(space).getCount());
            }
        }
    }

    private static void fillEmptySlots(final Inventory inventory, final ItemStack rest) {
        for (int slot = 0; slot < inventory.items.size() && !rest.isEmpty(); slot++) {
            if (inventory.items.get(slot).isEmpty()) {
                inventory.setItem(slot, rest.split(StacksmithToolRules.getConfiguredMaxStackSize(rest)));
            }
        }
    }

    private static void dropRest(final ServerPlayer player, final ItemStack rest) {
        Component message = Component.literal(
            "Inventory full: dropped " + rest.getCount() + " x " + rest.getHoverName().getString()
        );
        ItemEntity dropped = player.drop(rest, false);
        if (dropped != null) {
            dropped.setExtendedLifetime();
        }
        player.displayClientMessage(message, true);
    }
}
