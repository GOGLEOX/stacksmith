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
            "Stacksmith configuration.",
            "Stacksmith allows identical durability tools to be stored in stacks when they are compatible.",
            "When a tool is about to lose durability, it is split off the stack and the rest goes back to the inventory."
        );

        builder.push("general");

        ENABLE_PICKAXES = builder
            .comment(
                "Enables Stacksmith support for pickaxes.",
                "When enabled, stacked pickaxes are split into single items before vanilla use or durability handling."
            )
            .define("enablePickaxes", true);

        ENABLE_AXES = builder
            .comment(
                "Enables Stacksmith support for axes.",
                "When enabled, stacked axes are split into single items before vanilla use or durability handling."
            )
            .define("enableAxes", true);

        ENABLE_SHOVELS = builder
            .comment(
                "Enables Stacksmith support for shovels.",
                "When enabled, stacked shovels are split into single items before vanilla use or durability handling."
            )
            .define("enableShovels", true);

        ENABLE_HOES = builder
            .comment(
                "Enables Stacksmith support for hoes.",
                "When enabled, stacked hoes are split into single items before vanilla use or durability handling."
            )
            .define("enableHoes", true);

        ENABLE_SWORDS = builder
            .comment(
                "Enables Stacksmith support for swords.",
                "When enabled, stacked swords are split into single items before vanilla use or durability handling."
            )
            .define("enableSwords", true);

        MAX_TOOL_STACK_SIZE = builder
            .comment(
                "Maximum reserved stack size for supported tools.",
                "Even with larger stored stacks, tools must still be split into single items before vanilla interaction."
            )
            .defineInRange("maxToolStackSize", 16, 2, 64);

        REQUIRE_EXACT_NBT_MATCH = builder
            .comment(
                "Requires tools to have identical NBT before they can be considered stack-compatible.",
                "This applies to inventory merging, stacked storage, and compatible replacement checks.",
                "When disabled, merged tools lose their own data and take that of the stack they join."
            )
            .define("requireExactNbtMatch", true);

        REQUIRE_EXACT_DAMAGE_MATCH = builder
            .comment(
                "Requires tools to have identical damage values before they can be considered stack-compatible.",
                "This prevents tools with different durability states from merging unless disabled.",
                "When disabled, merged tools all take the damage of the stack they join."
            )
            .define("requireExactDamageMatch", true);

        ENABLE_DEBUG_LOGGING = builder
            .comment(
                "Enables additional Stacksmith debug logging for stacking, split-before-use, and refill behavior.",
                "Disabled by default to keep logs clean."
            )
            .define("enableDebugLogging", false);

        ENABLE_MODDED_TOOLS = builder
            .comment(
                "Enables Stacksmith support for modded tool items detected through class and tag rules.",
                "Unsupported items remain vanilla when this is disabled."
            )
            .define("enableModdedTools", true);

        MODDED_TOOL_WHITELIST = builder
            .comment(
                "Explicit item IDs that Stacksmith should treat as stackable-tool candidates.",
                "Example: minecraft:diamond_pickaxe"
            )
            .defineListAllowEmpty(
                List.of("moddedToolWhitelist"),
                List.of(),
                StacksmithConfig::isItemId
            );

        MODDED_TOOL_BLACKLIST = builder
            .comment(
                "Explicit item IDs that Stacksmith should never treat as stackable-tool candidates.",
                "Example: othermod:custom_hammer"
            )
            .defineListAllowEmpty(
                List.of("moddedToolBlacklist"),
                List.of(),
                StacksmithConfig::isItemId
            );

        ALLOW_TOOL_CLASSES = builder
            .comment(
                "Allows modded-tool detection through known tool item classes such as TieredItem and DiggerItem.",
                "Blacklist entries still override class-based matches."
            )
            .define("allowToolClasses", true);

        ALLOW_TOOL_TAGS = builder
            .comment(
                "Allows modded-tool detection through Stacksmith item tags.",
                "The stacksmith:stackable_tools tag allows support and stacksmith:blacklisted_tools blocks support."
            )
            .define("allowToolTags", true);

        ENABLE_AUTO_REFILL_ON_BREAK = builder
            .comment(
                "Automatically refills an empty hand slot after a supported tool breaks.",
                "Refills are server-side only and only use tools that match the broken tool's compatibility profile."
            )
            .define("enableAutoRefillOnBreak", true);

        REFILL_FROM_STACKS_FIRST = builder
            .comment(
                "Prefer extracting one tool from a compatible Stacksmith stack before using matching single tools.",
                "This helps preserve stacked storage when multiple compatible replacements exist."
            )
            .define("refillFromStacksFirst", true);

        REFILL_SINGLE_TOOLS_IF_NO_STACK = builder
            .comment(
                "Allows refilling from a matching single tool when no compatible Stacksmith stack is available.",
                "Disabled means only matching stacks may auto-refill broken tools."
            )
            .define("refillSingleToolsIfNoStack", true);

        builder.pop();

        SPEC = builder.build();
    }

    private static boolean isItemId(final Object value) {
        return value instanceof String stringValue && stringValue.matches("[a-z0-9_.-]+:[a-z0-9_./-]+");
    }

    private StacksmithConfig() {
    }
}
