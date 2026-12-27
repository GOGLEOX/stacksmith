package com.gogleox.stacksmith.tool;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.gogleox.stacksmith.StacksmithConfig;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class StacksmithSharedWearTest {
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
    void singleToolTakesFullWear() {
        assertEquals(3, StacksmithToolSplitter.shareWear(new ItemStack(Items.IRON_PICKAXE), 3, RandomSource.create(1)));
    }

    @Test
    void wearIsDividedByStackSize() {
        ItemStack stack = new ItemStack(Items.IRON_PICKAXE, 16);
        RandomSource random = RandomSource.create(1);
        int total = 0;
        for (int use = 0; use < 160_000; use++) {
            total += StacksmithToolSplitter.shareWear(stack, 1, random);
        }

        assertEquals(10_000, total, 400);
        assertEquals(2, StacksmithToolSplitter.shareWear(stack, 32, random));
    }

    @Test
    void unsupportedItemsAreLeftAlone() {
        assertEquals(5, StacksmithToolSplitter.shareWear(new ItemStack(Items.COBBLESTONE, 16), 5, RandomSource.create(1)));
    }

    @Test
    void identicalIgnoresLoosenedConfig() {
        StacksmithConfig.REQUIRE_EXACT_DAMAGE_MATCH.set(false);
        ItemStack worn = new ItemStack(Items.IRON_PICKAXE);
        worn.setDamageValue(5);

        assertTrue(StacksmithToolRules.canStackTogether(worn, new ItemStack(Items.IRON_PICKAXE)));
        assertFalse(StacksmithToolRules.isIdentical(worn, new ItemStack(Items.IRON_PICKAXE)));
    }
}
