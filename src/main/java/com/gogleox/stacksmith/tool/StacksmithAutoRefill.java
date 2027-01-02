package com.gogleox.stacksmith.tool;

import com.gogleox.stacksmith.StacksmithConfig;
import com.gogleox.stacksmith.StacksmithMod;
import net.minecraft.core.NonNullList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerDestroyItemEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = StacksmithMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class StacksmithAutoRefill {
    private StacksmithAutoRefill() {
    }

    @SubscribeEvent
    public static void onPlayerDestroyItem(final PlayerDestroyItemEvent event) {
        InteractionHand hand = event.getHand();
        if (hand == null || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (!StacksmithConfig.ENABLE_AUTO_REFILL_ON_BREAK.get()) {
            return;
        }

        ItemStack brokenTool = event.getOriginal().copy();
        if (!StacksmithToolRules.isSupportedTool(brokenTool)) {
            return;
        }

        // Player.attack clears the hand right after this event, which would delete a replacement placed here.
        // Queue the refill so it runs once the attack is done.
        int selectedSlot = player.getInventory().selected;
        MinecraftServer server = player.server;
        server.tell(new TickTask(server.getTickCount(), () -> refill(player, hand, selectedSlot, brokenTool)));
    }

    private static void refill(
        final ServerPlayer player,
        final InteractionHand hand,
        final int selectedSlot,
        final ItemStack brokenTool
    ) {
        if (player.isRemoved() || player.isDeadOrDying()) {
            return;
        }

        Inventory inventory = player.getInventory();
        int targetSlot = hand == InteractionHand.MAIN_HAND ? selectedSlot : Inventory.SLOT_OFFHAND;
        if (!inventory.getItem(targetSlot).isEmpty()) {
            return;
        }

        ItemStack replacement = extractReplacement(
            collectInventorySlots(inventory, hand),
            brokenTool,
            StacksmithConfig.REFILL_FROM_STACKS_FIRST.get(),
            StacksmithConfig.REFILL_SINGLE_TOOLS_IF_NO_STACK.get()
        );

        if (replacement.isEmpty()) {
            StacksmithMod.debug("{} broke, no matching spare found", brokenTool.getItem());
            return;
        }

        StacksmithMod.debug("{} broke, refilled from the inventory", brokenTool.getItem());
        inventory.setItem(targetSlot, replacement);
        inventory.setChanged();
        player.containerMenu.broadcastChanges();
    }

    public static ItemStack extractReplacement(
        final List<InventorySlotRef> inventorySlots,
        final ItemStack brokenTool,
        final boolean refillFromStacksFirst,
        final boolean refillSingleToolsIfNoStack
    ) {
        if (refillFromStacksFirst) {
            ItemStack stackedReplacement = extractFirstMatch(inventorySlots, brokenTool, true);
            if (!stackedReplacement.isEmpty()) {
                return stackedReplacement;
            }
        }

        if (refillSingleToolsIfNoStack) {
            ItemStack singleReplacement = extractFirstMatch(inventorySlots, brokenTool, false);
            if (!singleReplacement.isEmpty()) {
                return singleReplacement;
            }
        }

        if (!refillFromStacksFirst) {
            return extractFirstMatch(inventorySlots, brokenTool, true);
        }

        return ItemStack.EMPTY;
    }

    static List<InventorySlotRef> collectInventorySlots(final Inventory inventory, final InteractionHand emptyHand) {
        List<InventorySlotRef> slots = new ArrayList<>();

        for (int slot = 0; slot < inventory.items.size(); slot++) {
            slots.add(new InventorySlotRef(inventory.items, slot));
        }

        for (int slot = 0; slot < inventory.offhand.size(); slot++) {
            if (emptyHand == InteractionHand.OFF_HAND && slot == 0) {
                continue;
            }

            slots.add(new InventorySlotRef(inventory.offhand, slot));
        }

        return slots;
    }

    private static ItemStack extractFirstMatch(
        final List<InventorySlotRef> inventorySlots,
        final ItemStack brokenTool,
        final boolean requireStack
    ) {
        for (InventorySlotRef slotRef : inventorySlots) {
            ItemStack candidate = slotRef.get();
            if (!isCompatibleReplacement(brokenTool, candidate, requireStack)) {
                continue;
            }

            return requireStack ? slotRef.extractOne() : slotRef.takeStack();
        }

        return ItemStack.EMPTY;
    }

    private static boolean isCompatibleReplacement(
        final ItemStack brokenTool,
        final ItemStack candidate,
        final boolean requireStack
    ) {
        if (candidate.isEmpty()) {
            return false;
        }

        if (requireStack && candidate.getCount() <= 1) {
            return false;
        }

        if (!requireStack && candidate.getCount() != 1) {
            return false;
        }

        return StacksmithToolRules.canRefillFrom(brokenTool, candidate);
    }

    public static final class InventorySlotRef {
        private final NonNullList<ItemStack> container;
        private final int slot;

        public InventorySlotRef(final NonNullList<ItemStack> container, final int slot) {
            this.container = container;
            this.slot = slot;
        }

        public ItemStack get() {
            return this.container.get(this.slot);
        }

        public ItemStack extractOne() {
            ItemStack source = get();
            ItemStack extracted = source.split(1);
            if (source.isEmpty()) {
                this.container.set(this.slot, ItemStack.EMPTY);
            }
            return extracted;
        }

        public ItemStack takeStack() {
            ItemStack source = get();
            this.container.set(this.slot, ItemStack.EMPTY);
            return source;
        }
    }
}
