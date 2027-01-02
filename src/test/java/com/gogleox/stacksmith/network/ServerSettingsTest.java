package com.gogleox.stacksmith.network;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.gogleox.stacksmith.StacksmithConfig;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ServerSettingsTest {
    @BeforeEach
    void setUp() {
        StacksmithConfig.SPEC.setConfig(CommentedConfig.inMemory());
    }

    @AfterEach
    void tearDown() {
        ServerSettings.forget();
        StacksmithConfig.SPEC.setConfig(CommentedConfig.inMemory());
    }

    @Test
    void serverValuesApplyUntilForgotten() {
        StacksmithConfig.MAX_TOOL_STACK_SIZE.set(24);
        StacksmithConfig.ENABLE_SWORDS.set(false);
        StacksmithConfig.MODDED_TOOL_BLACKLIST.set(List.of("othermod:*"));
        CompoundTag sent = ServerSettings.write();
        StacksmithConfig.SPEC.setConfig(CommentedConfig.inMemory());

        ServerSettings.use(sent);
        assertEquals(24, ServerSettings.get(StacksmithConfig.MAX_TOOL_STACK_SIZE));
        assertFalse(ServerSettings.get(StacksmithConfig.ENABLE_SWORDS));
        assertEquals(List.of("othermod:*"), ServerSettings.get(StacksmithConfig.MODDED_TOOL_BLACKLIST));

        ServerSettings.forget();
        assertEquals(16, ServerSettings.get(StacksmithConfig.MAX_TOOL_STACK_SIZE));
        assertTrue(ServerSettings.get(StacksmithConfig.ENABLE_SWORDS));
    }

    @Test
    void missingOrOddValuesAreHandled() {
        StacksmithConfig.ENABLE_AXES.set(false);
        CompoundTag sent = new CompoundTag();
        sent.putInt("maxToolStackSize", 5000);
        sent.putString("enableSwords", "no");

        ServerSettings.use(sent);
        assertEquals(64, ServerSettings.get(StacksmithConfig.MAX_TOOL_STACK_SIZE));
        assertTrue(ServerSettings.get(StacksmithConfig.ENABLE_SWORDS));
        assertFalse(ServerSettings.get(StacksmithConfig.ENABLE_AXES));
    }
}
