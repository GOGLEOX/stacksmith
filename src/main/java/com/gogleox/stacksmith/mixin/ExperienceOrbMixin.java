package com.gogleox.stacksmith.mixin;

import com.gogleox.stacksmith.tool.StacksmithToolRules;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Predicate;

@Mixin(ExperienceOrb.class)
abstract class ExperienceOrbMixin {
    // Mending would repair every tool in a held stack for the price of one.
    @ModifyArg(
        method = "repairPlayerItems",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getRandomItemWith(Lnet/minecraft/world/item/enchantment/Enchantment;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Predicate;)Ljava/util/Map$Entry;"
        ),
        index = 2
    )
    private Predicate<ItemStack> stacksmith$onlyMendSingleTools(final Predicate<ItemStack> original) {
        return stack -> original.test(stack) && (stack.getCount() == 1 || !StacksmithToolRules.isSupportedTool(stack));
    }
}
