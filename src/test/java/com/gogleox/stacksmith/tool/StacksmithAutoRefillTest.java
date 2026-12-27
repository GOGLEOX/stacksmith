package com.gogleox.stacksmith.tool;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.gogleox.stacksmith.StacksmithConfig;
import net.minecraft.core.NonNullList;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class StacksmithAutoRefillTest {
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
        StacksmithConfig.SPEC.setConfig(CommentedConfig.inMemory());
    }

    @Test
    void diamondPickaxeBreaksReplacementPullsFromStack() {
        ItemStack broken = new ItemStack(Items.DIAMOND_PICKAXE);
        ItemStack source = new ItemStack(Items.DIAMOND_PICKAXE, 5);
        NonNullList<ItemStack> inventory = listWith(source);

        ItemStack replacement = StacksmithAutoRefill.extractReplacement(slots(inventory), broken, true, true);

        assertEquals(1, replacement.getCount());
        assertSame(Items.DIAMOND_PICKAXE, replacement.getItem());
        assertEquals(4, inventory.get(0).getCount());
    }

    @Test
    void wornOutToolRefillsFromFreshStack() {
        ItemStack broken = worn(new ItemStack(Items.IRON_PICKAXE));
        NonNullList<ItemStack> inventory = listWith(new ItemStack(Items.IRON_PICKAXE, 5));

        ItemStack replacement = StacksmithAutoRefill.extractReplacement(slots(inventory), broken, true, true);

        assertSame(Items.IRON_PICKAXE, replacement.getItem());
        assertEquals(1, replacement.getCount());
        assertEquals(0, replacement.getDamageValue());
        assertEquals(4, inventory.get(0).getCount());
    }

    @Test
    void wornOutToolRefillsFromFreshSingleTool() {
        ItemStack broken = worn(new ItemStack(Items.IRON_PICKAXE));
        NonNullList<ItemStack> inventory = listWith(new ItemStack(Items.IRON_PICKAXE));

        ItemStack replacement = StacksmithAutoRefill.extractReplacement(slots(inventory), broken, true, true);

        assertEquals(1, replacement.getCount());
        assertTrue(inventory.get(0).isEmpty());
    }

    @Test
    void wornOutToolStillNeedsMatchingEnchantments() {
        ItemStack broken = worn(enchanted(new ItemStack(Items.IRON_PICKAXE), 3));
        NonNullList<ItemStack> inventory = listWith(new ItemStack(Items.IRON_PICKAXE, 5));

        ItemStack replacement = StacksmithAutoRefill.extractReplacement(slots(inventory), broken, true, true);

        assertTrue(replacement.isEmpty());
        assertEquals(5, inventory.get(0).getCount());
    }

    @Test
    void axeBreaksReplacementPullsFromSameToolStack() {
        ItemStack broken = new ItemStack(Items.IRON_AXE);
        ItemStack source = new ItemStack(Items.IRON_AXE, 3);
        NonNullList<ItemStack> inventory = listWith(source);

        ItemStack replacement = StacksmithAutoRefill.extractReplacement(slots(inventory), broken, true, true);

        assertEquals(1, replacement.getCount());
        assertSame(Items.IRON_AXE, replacement.getItem());
        assertEquals(2, inventory.get(0).getCount());
    }

    @Test
    void toolBreaksWithNoMatchingReplacementSlotRemainsEmpty() {
        ItemStack broken = new ItemStack(Items.DIAMOND_PICKAXE);
        NonNullList<ItemStack> inventory = listWith(new ItemStack(Items.IRON_PICKAXE, 3));

        ItemStack replacement = StacksmithAutoRefill.extractReplacement(slots(inventory), broken, true, true);

        assertTrue(replacement.isEmpty());
        assertEquals(3, inventory.get(0).getCount());
    }

    @Test
    void enchantedToolOnlyRefillsFromIdenticalEnchantedTool() {
        ItemStack broken = enchanted(new ItemStack(Items.DIAMOND_PICKAXE), 3);
        ItemStack wrong = enchanted(new ItemStack(Items.DIAMOND_PICKAXE, 2), 1);
        ItemStack right = enchanted(new ItemStack(Items.DIAMOND_PICKAXE, 2), 3);
        NonNullList<ItemStack> inventory = listWith(wrong, right);

        ItemStack replacement = StacksmithAutoRefill.extractReplacement(slots(inventory), broken, true, true);

        assertEquals(1, replacement.getEnchantmentLevel(Enchantments.UNBREAKING));
        assertEquals(3, replacement.getEnchantmentLevel(Enchantments.BLOCK_FORTUNE));
        assertEquals(2, inventory.get(0).getCount());
        assertEquals(1, inventory.get(1).getCount());
    }

    @Test
    void renamedToolOnlyRefillsFromIdenticalRenamedTool() {
        ItemStack broken = named(new ItemStack(Items.DIAMOND_PICKAXE), "Alpha");
        ItemStack wrong = named(new ItemStack(Items.DIAMOND_PICKAXE, 2), "Beta");
        ItemStack right = named(new ItemStack(Items.DIAMOND_PICKAXE, 2), "Alpha");
        NonNullList<ItemStack> inventory = listWith(wrong, right);

        ItemStack replacement = StacksmithAutoRefill.extractReplacement(slots(inventory), broken, true, true);

        assertEquals("Alpha", replacement.getHoverName().getString());
        assertEquals(2, inventory.get(0).getCount());
        assertEquals(1, inventory.get(1).getCount());
    }

    @Test
    void blacklistedToolDoesNotRefill() {
        StacksmithConfig.MODDED_TOOL_BLACKLIST.set(List.of("minecraft:diamond_pickaxe"));
        ItemStack broken = new ItemStack(Items.DIAMOND_PICKAXE);
        ItemStack source = new ItemStack(Items.DIAMOND_PICKAXE, 2);

        ItemStack replacement = StacksmithAutoRefill.extractReplacement(slots(listWith(source)), broken, true, true);

        assertTrue(replacement.isEmpty());
    }

    @Test
    void supportedModdedToolRefillsOnlyWhenMetadataMatches() {
        ItemStack broken = named(new ItemStack(Items.DIAMOND_PICKAXE), "Proto");
        broken.setDamageValue(4);
        broken.addTagElement("ForgeCaps", capabilityPayload(1000, "water", "blink", "mining"));

        ItemStack wrongPayload = named(new ItemStack(Items.DIAMOND_PICKAXE, 2), "Proto");
        wrongPayload.setDamageValue(4);
        wrongPayload.addTagElement("ForgeCaps", capabilityPayload(250, "lava", "blink", "combat"));

        ItemStack right = named(new ItemStack(Items.DIAMOND_PICKAXE, 2), "Proto");
        right.setDamageValue(4);
        right.addTagElement("ForgeCaps", capabilityPayload(1000, "water", "blink", "mining"));

        NonNullList<ItemStack> inventory = listWith(wrongPayload, right);
        ItemStack replacement = StacksmithAutoRefill.extractReplacement(slots(inventory), broken, true, true);

        assertFalse(replacement.isEmpty());
        assertEquals(4, replacement.getDamageValue());
        assertEquals("Proto", replacement.getHoverName().getString());
        assertEquals(2, inventory.get(0).getCount());
        assertEquals(1, inventory.get(1).getCount());
    }

    private static NonNullList<ItemStack> listWith(final ItemStack... stacks) {
        NonNullList<ItemStack> list = NonNullList.withSize(stacks.length, ItemStack.EMPTY);
        for (int index = 0; index < stacks.length; index++) {
            list.set(index, stacks[index]);
        }
        return list;
    }

    private static List<StacksmithAutoRefill.InventorySlotRef> slots(final NonNullList<ItemStack> inventory) {
        return java.util.stream.IntStream.range(0, inventory.size())
            .mapToObj(index -> new StacksmithAutoRefill.InventorySlotRef(inventory, index))
            .toList();
    }

    private static ItemStack named(final ItemStack stack, final String name) {
        stack.setHoverName(net.minecraft.network.chat.Component.literal(name));
        return stack;
    }

    private static ItemStack worn(final ItemStack stack) {
        stack.setDamageValue(stack.getMaxDamage() - 1);
        return stack;
    }

    private static ItemStack enchanted(final ItemStack stack, final int fortuneLevel) {
        stack.enchant(Enchantments.UNBREAKING, 1);
        stack.enchant(Enchantments.BLOCK_FORTUNE, fortuneLevel);
        return stack;
    }

    private static net.minecraft.nbt.CompoundTag capabilityPayload(
        final int energy,
        final String fluid,
        final String spell,
        final String mode
    ) {
        net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
        tag.putInt("Energy", energy);
        tag.putString("Fluid", fluid);
        tag.putString("Spell", spell);
        tag.putString("Mode", mode);
        return tag;
    }
}
