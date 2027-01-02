package com.gogleox.stacksmith.tool;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.gogleox.stacksmith.StacksmithConfig;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class StacksmithToolRulesTest {
    @BeforeAll
    static void bootstrapMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @BeforeEach
    void setUp() {
        StacksmithConfig.SPEC.setConfig(CommentedConfig.inMemory());
        StacksmithConfig.ENABLE_PICKAXES.set(true);
        StacksmithConfig.ENABLE_AXES.set(true);
        StacksmithConfig.ENABLE_SHOVELS.set(true);
        StacksmithConfig.ENABLE_HOES.set(true);
        StacksmithConfig.ENABLE_SWORDS.set(true);
        StacksmithConfig.ENABLE_MODDED_TOOLS.set(true);
        StacksmithConfig.ALLOW_TOOL_CLASSES.set(true);
        StacksmithConfig.ALLOW_TOOL_TAGS.set(true);
        StacksmithConfig.REQUIRE_EXACT_DAMAGE_MATCH.set(true);
        StacksmithConfig.REQUIRE_EXACT_NBT_MATCH.set(true);
        StacksmithConfig.MODDED_TOOL_WHITELIST.set(List.of());
        StacksmithConfig.MODDED_TOOL_BLACKLIST.set(List.of());
    }

    @AfterEach
    void tearDown() {
        StacksmithConfig.MODDED_TOOL_WHITELIST.set(List.of());
        StacksmithConfig.MODDED_TOOL_BLACKLIST.set(List.of());
        StacksmithConfig.REQUIRE_EXACT_DAMAGE_MATCH.set(true);
        StacksmithConfig.REQUIRE_EXACT_NBT_MATCH.set(true);
        StacksmithConfig.ENABLE_SWORDS.set(true);
        StacksmithConfig.SPEC.setConfig(CommentedConfig.inMemory());
    }

    @Test
    void twoFreshIronPickaxesStack() {
        assertTrue(StacksmithToolRules.canStackTogether(new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.IRON_PICKAXE)));
    }

    @Test
    void supportedToolsRespectConfiguredMaxStackSize() {
        StacksmithConfig.MAX_TOOL_STACK_SIZE.set(24);

        assertTrue(StacksmithToolRules.isSupportedTool(new ItemStack(Items.IRON_PICKAXE)));
        assertFalse(StacksmithToolRules.isSupportedTool(new ItemStack(Items.COBBLESTONE)));
        assertTrue(StacksmithToolRules.getConfiguredMaxStackSize(new ItemStack(Items.IRON_PICKAXE)) == 24);
    }

    @Test
    void damagedAndUndamagedPickaxesDoNotStackWhenExactDamageIsRequired() {
        ItemStack damaged = new ItemStack(Items.IRON_PICKAXE);
        damaged.setDamageValue(5);

        assertFalse(StacksmithToolRules.canStackTogether(damaged, new ItemStack(Items.IRON_PICKAXE)));
    }

    @Test
    void damagedAndUndamagedPickaxesStackWhenExactDamageMismatchIsAllowed() {
        StacksmithConfig.REQUIRE_EXACT_DAMAGE_MATCH.set(false);
        ItemStack damaged = new ItemStack(Items.IRON_PICKAXE);
        damaged.setDamageValue(5);

        assertTrue(StacksmithToolRules.canStackTogether(damaged, new ItemStack(Items.IRON_PICKAXE)));
    }

    @Test
    void enchantedToolsOnlyStackWithIdenticalEnchantments() {
        ItemStack first = new ItemStack(Items.IRON_PICKAXE);
        first.enchant(Enchantments.UNBREAKING, 2);

        ItemStack second = new ItemStack(Items.IRON_PICKAXE);
        second.enchant(Enchantments.UNBREAKING, 3);

        assertFalse(StacksmithToolRules.canStackTogether(first, second));
    }

    @Test
    void renamedToolsOnlyStackWithIdenticalNames() {
        ItemStack first = new ItemStack(Items.IRON_PICKAXE);
        first.setHoverName(Component.literal("Alpha"));

        ItemStack second = new ItemStack(Items.IRON_PICKAXE);
        second.setHoverName(Component.literal("Beta"));

        assertFalse(StacksmithToolRules.canStackTogether(first, second));
    }

    @Test
    void swordsObeySwordConfig() {
        StacksmithConfig.ENABLE_SWORDS.set(false);
        ItemStack first = new ItemStack(Items.IRON_SWORD);
        ItemStack second = new ItemStack(Items.IRON_SWORD);

        assertFalse(StacksmithToolRules.canStackTogether(first, second));
        assertFalse(StacksmithToolRules.isSupportedTool(first));
    }

    @Test
    void whitelistedToolPathStacksWhenMetadataMatches() {
        StacksmithConfig.ENABLE_PICKAXES.set(false);
        StacksmithConfig.ENABLE_MODDED_TOOLS.set(false);
        StacksmithConfig.MODDED_TOOL_WHITELIST.set(List.of("minecraft:diamond_pickaxe"));

        ItemStack first = new ItemStack(Items.DIAMOND_PICKAXE);
        ItemStack second = new ItemStack(Items.DIAMOND_PICKAXE);

        assertTrue(StacksmithToolRules.canStackTogether(first, second));
    }

    @Test
    void blacklistedConfiguredToolDoesNotStack() {
        StacksmithConfig.MODDED_TOOL_BLACKLIST.set(List.of("minecraft:diamond_pickaxe"));
        ItemStack first = new ItemStack(Items.DIAMOND_PICKAXE);
        ItemStack second = new ItemStack(Items.DIAMOND_PICKAXE);

        assertFalse(StacksmithToolRules.isSupportedTool(first));
        assertFalse(StacksmithToolRules.canStackTogether(first, second));
    }

    @Test
    void configuredWhitelistPathAllowsStackingForEligibleToolId() {
        StacksmithConfig.ENABLE_PICKAXES.set(false);
        StacksmithConfig.ENABLE_MODDED_TOOLS.set(false);
        StacksmithConfig.MODDED_TOOL_WHITELIST.set(List.of("minecraft:diamond_pickaxe"));

        ItemStack first = new ItemStack(Items.DIAMOND_PICKAXE);
        ItemStack second = new ItemStack(Items.DIAMOND_PICKAXE);

        assertTrue(StacksmithToolRules.isSupportedTool(first));
        assertTrue(StacksmithToolRules.canStackTogether(first, second));
    }

    @Test
    void moddedToolWithDifferentNbtDoesNotMerge() {
        ItemStack first = new ItemStack(Items.DIAMOND_PICKAXE);
        first.getOrCreateTag().putString("Mode", "hammer");

        ItemStack second = new ItemStack(Items.DIAMOND_PICKAXE);
        second.getOrCreateTag().putString("Mode", "drill");

        assertFalse(StacksmithToolRules.canStackTogether(first, second));
    }

    @Test
    void moddedToolWithDifferentCustomMetadataPayloadDoesNotMerge() {
        ItemStack first = new ItemStack(Items.DIAMOND_PICKAXE);
        first.addTagElement("ForgeCaps", capabilityPayload(1000, "water", "blink", "mining"));

        ItemStack second = new ItemStack(Items.DIAMOND_PICKAXE);
        second.addTagElement("ForgeCaps", capabilityPayload(250, "lava", "blink", "combat"));

        assertFalse(StacksmithToolRules.canStackTogether(first, second));
    }

    @Test
    void moddedToolWithIdenticalCustomMetadataPayloadMerges() {
        ItemStack first = new ItemStack(Items.DIAMOND_PICKAXE);
        first.addTagElement("ForgeCaps", capabilityPayload(1000, "water", "blink", "mining"));

        ItemStack second = new ItemStack(Items.DIAMOND_PICKAXE);
        second.addTagElement("ForgeCaps", capabilityPayload(1000, "water", "blink", "mining"));

        assertTrue(StacksmithToolRules.canStackTogether(first, second));
    }

    private static CompoundTag capabilityPayload(final int energy, final String fluid, final String spell, final String mode) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("Energy", energy);
        tag.putString("Fluid", fluid);
        tag.putString("Spell", spell);
        tag.putString("Mode", mode);
        return tag;
    }

    @Test
    void moddedToolsFollowTheirOwnSwitches() {
        ItemStack pickaxe = new ItemStack(Items.IRON_PICKAXE);
        assertTrue(StacksmithToolRules.isDetectedTool(pickaxe, false));

        StacksmithConfig.ENABLE_MODDED_TOOLS.set(false);
        assertFalse(StacksmithToolRules.isDetectedTool(pickaxe, false));
        assertTrue(StacksmithToolRules.isDetectedTool(pickaxe, true));

        StacksmithConfig.ENABLE_MODDED_TOOLS.set(true);
        StacksmithConfig.ALLOW_TOOL_CLASSES.set(false);
        assertFalse(StacksmithToolRules.isDetectedTool(pickaxe, false));
        assertTrue(StacksmithToolRules.isDetectedTool(pickaxe, true));
    }

    @Test
    void blacklistCanCoverAWholeMod() {
        StacksmithConfig.MODDED_TOOL_BLACKLIST.set(List.of("othermod:*"));
        assertTrue(StacksmithToolRules.isSupportedTool(new ItemStack(Items.IRON_PICKAXE)));

        StacksmithConfig.MODDED_TOOL_BLACKLIST.set(List.of("minecraft:*"));
        assertFalse(StacksmithToolRules.isSupportedTool(new ItemStack(Items.IRON_PICKAXE)));
    }
}
