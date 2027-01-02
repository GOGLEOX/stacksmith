package com.gogleox.stacksmith.network;

import com.gogleox.stacksmith.StacksmithConfig;
import com.gogleox.stacksmith.StacksmithMod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraftforge.common.ForgeConfigSpec.BooleanValue;
import net.minecraftforge.common.ForgeConfigSpec.ConfigValue;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * The settings that decide what stacks. On someone else's server the client has to use the server's values,
 * otherwise it guesses wrong about every click until the server corrects it.
 */
public final class ServerSettings {
    private static final List<BooleanValue> SWITCHES = List.of(
        StacksmithConfig.ENABLE_PICKAXES,
        StacksmithConfig.ENABLE_AXES,
        StacksmithConfig.ENABLE_SHOVELS,
        StacksmithConfig.ENABLE_HOES,
        StacksmithConfig.ENABLE_SWORDS,
        StacksmithConfig.REQUIRE_EXACT_NBT_MATCH,
        StacksmithConfig.REQUIRE_EXACT_DAMAGE_MATCH,
        StacksmithConfig.ENABLE_MODDED_TOOLS,
        StacksmithConfig.ALLOW_TOOL_CLASSES,
        StacksmithConfig.ALLOW_TOOL_TAGS
    );
    private static final List<ConfigValue<List<? extends String>>> ITEM_LISTS = List.of(
        StacksmithConfig.MODDED_TOOL_WHITELIST,
        StacksmithConfig.MODDED_TOOL_BLACKLIST
    );

    /** Null unless this is a client on a server that sent its settings. */
    private static volatile Map<ConfigValue<?>, Object> received;

    private ServerSettings() {
    }

    @SuppressWarnings("unchecked")
    public static <T> T get(final ConfigValue<T> setting) {
        Map<ConfigValue<?>, Object> settings = received;
        Object value = settings == null ? null : settings.get(setting);
        return value == null ? setting.get() : (T) value;
    }

    /** Settings are sent by name, so versions with more or fewer settings still understand each other. */
    static CompoundTag write() {
        CompoundTag tag = new CompoundTag();
        for (BooleanValue setting : SWITCHES) {
            tag.putBoolean(name(setting), setting.get());
        }

        tag.putInt(name(StacksmithConfig.MAX_TOOL_STACK_SIZE), StacksmithConfig.MAX_TOOL_STACK_SIZE.get());

        for (ConfigValue<List<? extends String>> setting : ITEM_LISTS) {
            ListTag list = new ListTag();
            setting.get().forEach(id -> list.add(StringTag.valueOf(id)));
            tag.put(name(setting), list);
        }

        return tag;
    }

    static void use(final CompoundTag tag) {
        Map<ConfigValue<?>, Object> settings = new IdentityHashMap<>();
        for (BooleanValue setting : SWITCHES) {
            if (tag.contains(name(setting), Tag.TAG_BYTE)) {
                settings.put(setting, tag.getBoolean(name(setting)));
            }
        }

        String size = name(StacksmithConfig.MAX_TOOL_STACK_SIZE);
        if (tag.contains(size, Tag.TAG_INT)) {
            settings.put(StacksmithConfig.MAX_TOOL_STACK_SIZE, Mth.clamp(tag.getInt(size), 2, 64));
        }

        for (ConfigValue<List<? extends String>> setting : ITEM_LISTS) {
            if (tag.contains(name(setting), Tag.TAG_LIST)) {
                settings.put(setting, tag.getList(name(setting), Tag.TAG_STRING).stream().map(Tag::getAsString).toList());
            }
        }

        received = settings;
        StacksmithMod.debug("Using the server's settings: {}", tag);
    }

    public static void forget() {
        received = null;
    }

    private static String name(final ConfigValue<?> setting) {
        List<String> path = setting.getPath();
        return path.get(path.size() - 1);
    }
}
