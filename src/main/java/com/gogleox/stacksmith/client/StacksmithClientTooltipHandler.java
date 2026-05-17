package com.gogleox.stacksmith.client;

import com.gogleox.stacksmith.StacksmithMod;
import com.gogleox.stacksmith.tool.StacksmithToolRules;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = StacksmithMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class StacksmithClientTooltipHandler {
    private static final Component STACKED_TOOL_TOOLTIP =
        Component.literal("Stacksmith: splits before use").withStyle(ChatFormatting.DARK_GRAY);

    private StacksmithClientTooltipHandler() {
    }

    @SubscribeEvent
    public static void onItemTooltip(final ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.getCount() <= 1 || !StacksmithToolRules.isSupportedTool(stack)) {
            return;
        }

        if (!event.getToolTip().contains(STACKED_TOOL_TOOLTIP)) {
            event.getToolTip().add(STACKED_TOOL_TOOLTIP);
        }
    }
}
