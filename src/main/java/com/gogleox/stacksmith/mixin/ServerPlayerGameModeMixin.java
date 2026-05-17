package com.gogleox.stacksmith.mixin;

import com.gogleox.stacksmith.tool.StacksmithToolExtraction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerGameMode.class)
abstract class ServerPlayerGameModeMixin {
    @Shadow
    @Final
    protected ServerPlayer player;

    @Inject(method = "useItem", at = @At("HEAD"), cancellable = true)
    private void stacksmith$splitBeforeServerUseItem(
        final ServerPlayer player,
        final Level level,
        final ItemStack stack,
        final InteractionHand hand,
        final CallbackInfoReturnable<InteractionResult> cir
    ) {
        ItemStack extracted = StacksmithToolExtraction.extractSingleMatchingTool(player, hand, stack);
        if (extracted != stack) {
            cir.setReturnValue(((ServerPlayerGameMode) (Object) this).useItem(player, level, extracted, hand));
        }
    }

    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void stacksmith$splitBeforeServerUseItemOn(
        final ServerPlayer player,
        final Level level,
        final ItemStack stack,
        final InteractionHand hand,
        final BlockHitResult hitResult,
        final CallbackInfoReturnable<InteractionResult> cir
    ) {
        ItemStack extracted = StacksmithToolExtraction.extractSingleMatchingTool(player, hand, stack);
        if (extracted != stack) {
            cir.setReturnValue(((ServerPlayerGameMode) (Object) this).useItemOn(player, level, extracted, hand, hitResult));
        }
    }

    @Inject(method = "destroyBlock", at = @At("HEAD"))
    private void stacksmith$splitBeforeDestroyBlock(final BlockPos pos, final CallbackInfoReturnable<Boolean> cir) {
        StacksmithToolExtraction.extractSingleToolFromMainHand(this.player);
    }

    @Inject(method = "handleBlockBreakAction", at = @At("HEAD"))
    private void stacksmith$splitBeforeHandleBlockBreakAction(
        final BlockPos pos,
        final ServerboundPlayerActionPacket.Action action,
        final Direction direction,
        final int worldHeight,
        final int sequence,
        final CallbackInfo ci
    ) {
        StacksmithToolExtraction.extractSingleToolFromMainHand(this.player);
    }
}
