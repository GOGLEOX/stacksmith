package com.gogleox.stacksmith.mixin;

import com.gogleox.stacksmith.tool.StacksmithToolRules;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * An anvil uses up everything in its second slot and repairs everything in its first one, so a stack of tools
 * would be eaten or repaired for the price of one. Like the grindstone, it now only combines single tools.
 * Renaming a whole stack still works.
 */
@Mixin(AnvilMenu.class)
abstract class AnvilMenuMixin extends ItemCombinerMenu {
    @Shadow
    @Final
    private DataSlot cost;

    private AnvilMenuMixin(
        final MenuType<?> type,
        final int containerId,
        final Inventory inventory,
        final ContainerLevelAccess access
    ) {
        super(type, containerId, inventory, access);
    }

    @Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
    private void stacksmith$onlyCombineSingleTools(final CallbackInfo ci) {
        Container inputs = this.inputSlots;
        if (inputs.getItem(1).isEmpty()) {
            return;
        }

        if (stacksmith$isToolStack(inputs.getItem(0)) || stacksmith$isToolStack(inputs.getItem(1))) {
            this.resultSlots.setItem(0, ItemStack.EMPTY);
            this.cost.set(0);
            this.broadcastChanges();
            ci.cancel();
        }
    }

    private static boolean stacksmith$isToolStack(final ItemStack stack) {
        return stack.getCount() > 1 && StacksmithToolRules.isSupportedTool(stack);
    }
}
