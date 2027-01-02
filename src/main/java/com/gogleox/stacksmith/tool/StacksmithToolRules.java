package com.gogleox.stacksmith.tool;

import com.gogleox.stacksmith.StacksmithConfig;
import com.gogleox.stacksmith.network.ServerSettings;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TieredItem;

import java.util.List;
import java.util.Objects;

public final class StacksmithToolRules {
    private static final TagKey<Item> STACKABLE_TOOLS_TAG = ItemTags.create(new ResourceLocation("stacksmith", "stackable_tools"));
    private static final TagKey<Item> BLACKLISTED_TOOLS_TAG = ItemTags.create(new ResourceLocation("stacksmith", "blacklisted_tools"));
    private static final String TAG_DAMAGE = "Damage";
    private static final String TAG_REPAIR_COST = "RepairCost";
    private static final String TAG_ENCHANTMENTS = "Enchantments";
    private static final String TAG_DISPLAY = "display";
    private static final String TAG_NAME = "Name";
    private static final int TAG_TYPE_COMPOUND = 10;
    private static final int TAG_TYPE_LIST = 9;

    private StacksmithToolRules() {
    }

    public static boolean isSupportedTool(final ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        if (isBlacklisted(stack)) {
            return false;
        }

        if (isWhitelisted(stack)) {
            return true;
        }

        if (isTaggedStackable(stack)) {
            return true;
        }

        // Things like throwing knives already stack on their own and are used up one at a time.
        if (stack.getItem().getMaxStackSize(stack) > 1) {
            return false;
        }

        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return isDetectedTool(stack, ResourceLocation.DEFAULT_NAMESPACE.equals(id.getNamespace()));
    }

    public static boolean isEnabledToolType(final ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        Item item = stack.getItem();

        if (item instanceof PickaxeItem) {
            return ServerSettings.get(StacksmithConfig.ENABLE_PICKAXES);
        }
        if (item instanceof AxeItem) {
            return ServerSettings.get(StacksmithConfig.ENABLE_AXES);
        }
        if (item instanceof ShovelItem) {
            return ServerSettings.get(StacksmithConfig.ENABLE_SHOVELS);
        }
        if (item instanceof HoeItem) {
            return ServerSettings.get(StacksmithConfig.ENABLE_HOES);
        }
        if (item instanceof SwordItem) {
            return ServerSettings.get(StacksmithConfig.ENABLE_SWORDS);
        }

        return false;
    }

    public static boolean canStackTogether(final ItemStack a, final ItemStack b) {
        if (ServerSettings.get(StacksmithConfig.REQUIRE_EXACT_DAMAGE_MATCH) && a.getDamageValue() != b.getDamageValue()) {
            return false;
        }

        return sameToolIgnoringDamage(a, b);
    }

    /** Damage is ignored here: a tool that just broke is worn out, so it never matches a fresh spare. */
    public static boolean canRefillFrom(final ItemStack brokenTool, final ItemStack replacementCandidate) {
        return sameToolIgnoringDamage(brokenTool, replacementCandidate);
    }

    /** Exact comparison that no config option can loosen. */
    public static boolean isIdentical(final ItemStack a, final ItemStack b) {
        return ItemStack.isSameItem(a, b) && Objects.equals(a.getTag(), b.getTag()) && a.areCapsCompatible(b);
    }

    private static boolean sameToolIgnoringDamage(final ItemStack a, final ItemStack b) {
        if (!isSupportedTool(a) || !isSupportedTool(b)) {
            return false;
        }

        if (!ItemStack.isSameItem(a, b)) {
            return false;
        }

        // Mods can keep energy, upgrades or stored items outside the normal item data.
        if (!a.areCapsCompatible(b)) {
            return false;
        }

        if (ServerSettings.get(StacksmithConfig.REQUIRE_EXACT_NBT_MATCH) && !sameRemainingNbt(a, b)) {
            return false;
        }

        if (!sameEnchantments(a, b)) {
            return false;
        }

        if (!sameCustomName(a, b)) {
            return false;
        }

        return sameRepairCost(a, b);
    }

    public static int getConfiguredMaxStackSize(final ItemStack stack) {
        return isSupportedTool(stack) ? ServerSettings.get(StacksmithConfig.MAX_TOOL_STACK_SIZE) : stack.getMaxStackSize();
    }

    static boolean isDetectedTool(final ItemStack stack, final boolean vanilla) {
        // Modded pickaxes, swords and so on extend the vanilla classes, so the class alone can't tell them apart.
        if (!vanilla && !(ServerSettings.get(StacksmithConfig.ENABLE_MODDED_TOOLS) && ServerSettings.get(StacksmithConfig.ALLOW_TOOL_CLASSES))) {
            return false;
        }

        if (isKnownToolType(stack.getItem())) {
            return isEnabledToolType(stack);
        }

        return !vanilla && (stack.getItem() instanceof TieredItem || stack.getItem() instanceof DiggerItem);
    }

    private static boolean isKnownToolType(final Item item) {
        return item instanceof PickaxeItem
            || item instanceof AxeItem
            || item instanceof ShovelItem
            || item instanceof HoeItem
            || item instanceof SwordItem;
    }

    private static boolean sameEnchantments(final ItemStack a, final ItemStack b) {
        return Objects.equals(getEnchantmentsTag(a), getEnchantmentsTag(b));
    }

    private static boolean sameRemainingNbt(final ItemStack a, final ItemStack b) {
        return Objects.equals(normalizeTagForComparison(a), normalizeTagForComparison(b));
    }

    private static boolean sameCustomName(final ItemStack a, final ItemStack b) {
        boolean aHasName = a.hasCustomHoverName();
        boolean bHasName = b.hasCustomHoverName();

        if (aHasName != bHasName) {
            return false;
        }

        if (!aHasName) {
            return true;
        }

        Component aName = a.getHoverName();
        Component bName = b.getHoverName();
        return Objects.equals(aName, bName);
    }

    private static boolean sameRepairCost(final ItemStack a, final ItemStack b) {
        boolean aHasRepairCost = hasRepairCost(a);
        boolean bHasRepairCost = hasRepairCost(b);

        if (aHasRepairCost != bHasRepairCost) {
            return false;
        }

        if (!aHasRepairCost) {
            return true;
        }

        return a.getTag().getInt(TAG_REPAIR_COST) == b.getTag().getInt(TAG_REPAIR_COST);
    }

    private static boolean hasRepairCost(final ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(TAG_REPAIR_COST);
    }

    private static ListTag getEnchantmentsTag(final ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(TAG_ENCHANTMENTS, TAG_TYPE_LIST)) {
            return null;
        }

        return tag.getList(TAG_ENCHANTMENTS, TAG_TYPE_COMPOUND).copy();
    }

    private static CompoundTag normalizeTagForComparison(final ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null) {
            return null;
        }

        CompoundTag normalized = tag.copy();
        normalized.remove(TAG_DAMAGE);
        normalized.remove(TAG_REPAIR_COST);
        normalized.remove(TAG_ENCHANTMENTS);

        if (normalized.contains(TAG_DISPLAY, TAG_TYPE_COMPOUND)) {
            CompoundTag display = normalized.getCompound(TAG_DISPLAY).copy();
            display.remove(TAG_NAME);

            if (display.isEmpty()) {
                normalized.remove(TAG_DISPLAY);
            } else {
                normalized.put(TAG_DISPLAY, display);
            }
        }

        return normalized.isEmpty() ? null : normalized;
    }

    private static boolean isWhitelisted(final ItemStack stack) {
        return containsConfiguredItemId(ServerSettings.get(StacksmithConfig.MODDED_TOOL_WHITELIST), stack);
    }

    private static boolean isBlacklisted(final ItemStack stack) {
        List<? extends String> blacklist = ServerSettings.get(StacksmithConfig.MODDED_TOOL_BLACKLIST);
        if (containsConfiguredItemId(blacklist, stack) || containsWholeMod(blacklist, stack)) {
            return true;
        }

        return ServerSettings.get(StacksmithConfig.ALLOW_TOOL_TAGS) && stack.is(BLACKLISTED_TOOLS_TAG);
    }

    private static boolean isTaggedStackable(final ItemStack stack) {
        return ServerSettings.get(StacksmithConfig.ALLOW_TOOL_TAGS) && stack.is(STACKABLE_TOOLS_TAG);
    }

    private static boolean containsConfiguredItemId(final List<? extends String> configuredIds, final ItemStack stack) {
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return itemId != null && configuredIds.contains(itemId.toString());
    }

    private static boolean containsWholeMod(final List<? extends String> configuredIds, final ItemStack stack) {
        return !configuredIds.isEmpty()
            && configuredIds.contains(BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace() + ":*");
    }
}
