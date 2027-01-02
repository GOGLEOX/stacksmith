package com.gogleox.stacksmith;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

public final class StacksmithConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue ENABLE_PICKAXES;
    public static final ForgeConfigSpec.BooleanValue ENABLE_AXES;
    public static final ForgeConfigSpec.BooleanValue ENABLE_SHOVELS;
    public static final ForgeConfigSpec.BooleanValue ENABLE_HOES;
    public static final ForgeConfigSpec.BooleanValue ENABLE_SWORDS;
    public static final ForgeConfigSpec.IntValue MAX_TOOL_STACK_SIZE;
    public static final ForgeConfigSpec.BooleanValue REQUIRE_EXACT_NBT_MATCH;
    public static final ForgeConfigSpec.BooleanValue REQUIRE_EXACT_DAMAGE_MATCH;
    public static final ForgeConfigSpec.BooleanValue ENABLE_DEBUG_LOGGING;
    public static final ForgeConfigSpec.BooleanValue ENABLE_MODDED_TOOLS;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> MODDED_TOOL_WHITELIST;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> MODDED_TOOL_BLACKLIST;
    public static final ForgeConfigSpec.BooleanValue ALLOW_TOOL_CLASSES;
    public static final ForgeConfigSpec.BooleanValue ALLOW_TOOL_TAGS;
    public static final ForgeConfigSpec.BooleanValue ENABLE_AUTO_REFILL_ON_BREAK;
    public static final ForgeConfigSpec.BooleanValue REFILL_FROM_STACKS_FIRST;
    public static final ForgeConfigSpec.BooleanValue REFILL_SINGLE_TOOLS_IF_NO_STACK;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.comment(
            "Stacksmith settings. The defaults suit most players and modpacks.",
            "On a server, the server's settings count for everyone who joins. Restart after editing this file."
        );

        builder.push("general");

        ENABLE_PICKAXES = builder
            .comment(
                "Let pickaxes stack. Covers modded pickaxes too."
            )
            .define("enablePickaxes", true);

        ENABLE_AXES = builder
            .comment(
                "Let axes stack. Covers modded axes too."
            )
            .define("enableAxes", true);

        ENABLE_SHOVELS = builder
            .comment(
                "Let shovels stack. Covers modded shovels too."
            )
            .define("enableShovels", true);

        ENABLE_HOES = builder
            .comment(
                "Let hoes stack. Covers modded hoes too."
            )
            .define("enableHoes", true);

        ENABLE_SWORDS = builder
            .comment(
                "Let swords stack. Covers modded swords too."
            )
            .define("enableSwords", true);

        MAX_TOOL_STACK_SIZE = builder
            .comment(
                "How many identical tools fit in one slot."
            )
            .defineInRange("maxToolStackSize", 16, 2, 64);

        REQUIRE_EXACT_NBT_MATCH = builder
            .comment(
                "Only stack tools whose extra data (such as upgrades) is the same. Keep this on.",
                "When off, tools that join a stack lose their own data and take that of the stack."
            )
            .define("requireExactNbtMatch", true);

        REQUIRE_EXACT_DAMAGE_MATCH = builder
            .comment(
                "Only stack tools with the same wear. Keep this on.",
                "When off, tools that join a stack take the wear of that stack, so they can be repaired or worn down for free."
            )
            .define("requireExactDamageMatch", true);

        ENABLE_DEBUG_LOGGING = builder
            .comment(
                "Write every stack split and refill to the log. Useful for bug reports."
            )
            .define("enableDebugLogging", false);

        ENABLE_MODDED_TOOLS = builder
            .comment(
                "Let tools from other mods stack.",
                "When off, only vanilla tools stack, plus anything on the whitelist or in the stacksmith:stackable_tools tag."
            )
            .define("enableModdedTools", true);

        MODDED_TOOL_WHITELIST = builder
            .comment(
                "Items that should always stack, even if Stacksmith doesn't see them as tools.",
                "Example: [\"othermod:custom_hammer\"]"
            )
            .defineListAllowEmpty(
                List.of("moddedToolWhitelist"),
                List.of(),
                StacksmithConfig::isItemId
            );

        MODDED_TOOL_BLACKLIST = builder
            .comment(
                "Items that should never stack. This wins over every other setting.",
                "Use othermod:* to block everything from one mod.",
                "Example: [\"othermod:custom_hammer\", \"anothermod:*\"]"
            )
            .defineListAllowEmpty(
                List.of("moddedToolBlacklist"),
                List.of(),
                StacksmithConfig::isItemIdOrWholeMod
            );

        ALLOW_TOOL_CLASSES = builder
            .comment(
                "Detect tools from other mods automatically.",
                "When off, they only stack if they are on the whitelist or in the stacksmith:stackable_tools tag."
            )
            .define("allowToolClasses", true);

        ALLOW_TOOL_TAGS = builder
            .comment(
                "Use the item tags stacksmith:stackable_tools and stacksmith:blacklisted_tools, which data packs can fill."
            )
            .define("allowToolTags", true);

        ENABLE_AUTO_REFILL_ON_BREAK = builder
            .comment(
                "When a tool breaks, put a matching spare from your inventory in your hand."
            )
            .define("enableAutoRefillOnBreak", true);

        REFILL_FROM_STACKS_FIRST = builder
            .comment(
                "Take the spare from a stack first. When off, single tools are used first."
            )
            .define("refillFromStacksFirst", true);

        REFILL_SINGLE_TOOLS_IF_NO_STACK = builder
            .comment(
                "Also use single tools as spares. When off, only stacks are used."
            )
            .define("refillSingleToolsIfNoStack", true);

        builder.pop();

        SPEC = builder.build();
    }

    private static boolean isItemId(final Object value) {
        return value instanceof String stringValue && stringValue.matches("[a-z0-9_.-]+:[a-z0-9_./-]+");
    }

    private static boolean isItemIdOrWholeMod(final Object value) {
        return isItemId(value) || value instanceof String stringValue && stringValue.matches("[a-z0-9_.-]+:\\*");
    }

    private StacksmithConfig() {
    }
}
