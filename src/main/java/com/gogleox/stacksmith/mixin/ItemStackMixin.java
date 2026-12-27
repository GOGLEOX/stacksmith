package com.gogleox.stacksmith.mixin;

import com.gogleox.stacksmith.tool.StacksmithToolRules;
import com.gogleox.stacksmith.tool.StacksmithToolSplitter;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Consumer;

@Mixin(ItemStack.class)
abstract class ItemStackMixin {
    @Inject(method = "getMaxStackSize", at = @At("HEAD"), cancellable = true)
    private void stacksmith$overrideSupportedToolMaxStackSize(final CallbackInfoReturnable<Integer> cir) {
        ItemStack stack = stacksmith$self();
        if (StacksmithToolRules.isSupportedTool(stack)) {
            cir.setReturnValue(StacksmithToolRules.getConfiguredMaxStackSize(stack));
        }
    }

    @Inject(method = "isSameItemSameTags", at = @At("HEAD"), cancellable = true)
    private static void stacksmith$enforceSupportedToolMergeRules(
        final ItemStack first,
        final ItemStack second,
        final CallbackInfoReturnable<Boolean> cir
    ) {
        if (StacksmithToolRules.isSupportedTool(first) || StacksmithToolRules.isSupportedTool(second)) {
            cir.setReturnValue(StacksmithToolRules.canStackTogether(first, second));
        }
    }

    // The game uses matches() to decide whether a slot changed and has to be sent to the client.
    // It must stay exact even when the config allows different tools to merge.
    @Inject(method = "matches", at = @At("HEAD"), cancellable = true)
    private static void stacksmith$keepMatchesExact(
        final ItemStack first,
        final ItemStack second,
        final CallbackInfoReturnable<Boolean> cir
    ) {
        if (first != second && StacksmithToolRules.isSupportedTool(first) && StacksmithToolRules.isSupportedTool(second)) {
            cir.setReturnValue(first.getCount() == second.getCount() && StacksmithToolRules.isIdentical(first, second));
        }
    }

    // Every use that costs durability ends up in hurtAndBreak or hurt.
    @Inject(method = "hurtAndBreak", at = @At("HEAD"))
    private <T extends LivingEntity> void stacksmith$splitBeforeHurtAndBreak(
        final int amount,
        final T entity,
        final Consumer<T> onBreak,
        final CallbackInfo ci
    ) {
        if (entity instanceof ServerPlayer player) {
            StacksmithToolSplitter.splitHeldStack(player, stacksmith$self());
        }
    }

    @ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true)
    private int stacksmith$splitOrShareWear(
        final int amount,
        final int originalAmount,
        final RandomSource random,
        final ServerPlayer player
    ) {
        ItemStack stack = stacksmith$self();
        if (player != null) {
            StacksmithToolSplitter.splitHeldStack(player, stack);
        }

        return StacksmithToolSplitter.shareWear(stack, amount, random);
    }

    // The caller removes one tool and resets the damage. A stack that wore down together has to go as a whole,
    // otherwise the remaining tools would come back fully repaired.
    @Inject(method = "hurt", at = @At("RETURN"))
    private void stacksmith$breakSharedStack(
        final int amount,
        final RandomSource random,
        final ServerPlayer player,
        final CallbackInfoReturnable<Boolean> cir
    ) {
        ItemStack stack = stacksmith$self();
        if (cir.getReturnValueZ() && stack.getCount() > 1 && StacksmithToolRules.isSupportedTool(stack)) {
            stack.setCount(1);
        }
    }

    // Modded tools may spend energy or change their data without touching durability, so they split earlier.
    @Inject(method = "use", at = @At("HEAD"))
    private void stacksmith$splitBeforeUse(
        final Level level,
        final Player player,
        final InteractionHand hand,
        final CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir
    ) {
        StacksmithToolSplitter.splitModdedTool(player, stacksmith$self());
    }

    @Inject(method = "useOn", at = @At("HEAD"))
    private void stacksmith$splitBeforeUseOnBlock(
        final UseOnContext context,
        final CallbackInfoReturnable<InteractionResult> cir
    ) {
        StacksmithToolSplitter.splitModdedTool(context.getPlayer(), stacksmith$self());
    }

    @Inject(method = "interactLivingEntity", at = @At("HEAD"))
    private void stacksmith$splitBeforeInteractLivingEntity(
        final Player player,
        final LivingEntity target,
        final InteractionHand hand,
        final CallbackInfoReturnable<InteractionResult> cir
    ) {
        StacksmithToolSplitter.splitModdedTool(player, stacksmith$self());
    }

    @Inject(method = "hurtEnemy", at = @At("HEAD"))
    private void stacksmith$splitBeforeHurtEnemy(final LivingEntity target, final Player player, final CallbackInfo ci) {
        StacksmithToolSplitter.splitModdedTool(player, stacksmith$self());
    }

    @Inject(method = "mineBlock", at = @At("HEAD"))
    private void stacksmith$splitBeforeMineBlock(
        final Level level,
        final BlockState state,
        final BlockPos pos,
        final Player player,
        final CallbackInfo ci
    ) {
        StacksmithToolSplitter.splitModdedTool(player, stacksmith$self());
    }

    private ItemStack stacksmith$self() {
        return (ItemStack) (Object) this;
    }
}
