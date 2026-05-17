package com.gogleox.stacksmith.mixin;

import com.gogleox.stacksmith.tool.StacksmithToolExtraction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
abstract class PlayerMixin {
    @Inject(method = "attack", at = @At("HEAD"))
    private void stacksmith$splitBeforeAttack(final Entity target, final CallbackInfo ci) {
        Player player = (Player) (Object) this;
        StacksmithToolExtraction.extractSingleToolFromMainHand(player);
    }

    @Inject(method = "interactOn", at = @At("HEAD"))
    private void stacksmith$splitBeforeEntityInteraction(
        final Entity target,
        final InteractionHand hand,
        final CallbackInfoReturnable<InteractionResult> cir
    ) {
        Player player = (Player) (Object) this;
        StacksmithToolExtraction.extractSingleMatchingTool(player, hand, player.getItemInHand(hand));
    }
}
