package com.gogleox.stacksmith.mixin;

import com.gogleox.stacksmith.tool.StacksmithToolExtraction;
import com.gogleox.stacksmith.tool.StacksmithToolRules;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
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
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Consumer;

@Mixin(ItemStack.class)
abstract class ItemStackMixin {
    @Inject(method = "getMaxStackSize", at = @At("HEAD"), cancellable = true)
    private void stacksmith$overrideSupportedToolMaxStackSize(final CallbackInfoReturnable<Integer> cir) {
        ItemStack stack = (ItemStack) (Object) this;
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

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void stacksmith$splitBeforeItemUse(
        final Level level,
        final Player player,
        final InteractionHand hand,
        final CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir
    ) {
        ItemStack stack = (ItemStack) (Object) this;
        ItemStack extracted = StacksmithToolExtraction.extractSingleMatchingTool(player, hand, stack);
        if (extracted != stack) {
            cir.setReturnValue(extracted.use(level, player, hand));
        }
    }

    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void stacksmith$splitBeforeUseOnBlock(
        final UseOnContext context,
        final CallbackInfoReturnable<InteractionResult> cir
    ) {
        Player player = context.getPlayer();
        if (player == null) {
            return;
        }

        ItemStack stack = (ItemStack) (Object) this;
        ItemStack extracted = StacksmithToolExtraction.extractSingleMatchingTool(player, context.getHand(), stack);
        if (extracted != stack) {
            cir.setReturnValue(extracted.useOn(context));
        }
    }

    @Inject(method = "interactLivingEntity", at = @At("HEAD"), cancellable = true)
    private void stacksmith$splitBeforeInteractLivingEntity(
        final Player player,
        final LivingEntity target,
        final InteractionHand hand,
        final CallbackInfoReturnable<InteractionResult> cir
    ) {
        ItemStack stack = (ItemStack) (Object) this;
        ItemStack extracted = StacksmithToolExtraction.extractSingleMatchingTool(player, hand, stack);
        if (extracted != stack) {
            cir.setReturnValue(extracted.interactLivingEntity(player, target, hand));
        }
    }

    @Inject(method = "hurtEnemy", at = @At("HEAD"), cancellable = true)
    private void stacksmith$splitBeforeHurtEnemy(
        final LivingEntity target,
        final Player player,
        final CallbackInfo ci
    ) {
        ItemStack stack = (ItemStack) (Object) this;
        ItemStack extracted = StacksmithToolExtraction.extractSingleMatchingTool(player, InteractionHand.MAIN_HAND, stack);
        if (extracted != stack) {
            extracted.hurtEnemy(target, player);
            ci.cancel();
        }
    }

    @Inject(method = "mineBlock", at = @At("HEAD"), cancellable = true)
    private void stacksmith$splitBeforeMineBlock(
        final Level level,
        final BlockState state,
        final BlockPos pos,
        final Player player,
        final CallbackInfo ci
    ) {
        ItemStack stack = (ItemStack) (Object) this;
        ItemStack extracted = StacksmithToolExtraction.extractSingleMatchingTool(player, InteractionHand.MAIN_HAND, stack);
        if (extracted != stack) {
            extracted.mineBlock(level, state, pos, player);
            ci.cancel();
        }
    }

    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void stacksmith$splitBeforeDirectDurabilityDamage(
        final int amount,
        final net.minecraft.util.RandomSource random,
        final ServerPlayer serverPlayer,
        final CallbackInfoReturnable<Boolean> cir
    ) {
        if (serverPlayer == null) {
            return;
        }

        ItemStack stack = (ItemStack) (Object) this;
        ItemStack extracted = StacksmithToolExtraction.extractSingleMatchingTool(serverPlayer, InteractionHand.MAIN_HAND, stack);
        if (extracted != stack) {
            cir.setReturnValue(extracted.hurt(amount, random, serverPlayer));
        }
    }

    @Inject(method = "hurtAndBreak", at = @At("HEAD"), cancellable = true)
    private <T extends LivingEntity> void stacksmith$splitBeforeHurtAndBreak(
        final int amount,
        final T entity,
        final Consumer<T> onBreak,
        final CallbackInfo ci
    ) {
        if (!(entity instanceof Player player)) {
            return;
        }

        ItemStack stack = (ItemStack) (Object) this;
        ItemStack extracted = StacksmithToolExtraction.extractSingleMatchingTool(player, InteractionHand.MAIN_HAND, stack);
        if (extracted != stack) {
            extracted.hurtAndBreak(amount, entity, onBreak);
            ci.cancel();
        }
    }

}
