package com.gogleox.stacksmith;

import com.gogleox.stacksmith.network.StacksmithNetwork;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

import java.util.List;

@Mod(StacksmithMod.MOD_ID)
public final class StacksmithMod {
    public static final String MOD_ID = "stacksmith";
    private static final Logger LOGGER = LogUtils.getLogger();

    public StacksmithMod() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, StacksmithConfig.SPEC);
        MinecraftForge.EVENT_BUS.register(this);
        FMLJavaModLoadingContext.get().getModEventBus().addListener(StacksmithNetwork::onConfigReloaded);
        StacksmithNetwork.register();
    }

    /** Only writes when enableDebugLogging is on. */
    public static void debug(final String message, final Object... args) {
        if (StacksmithConfig.ENABLE_DEBUG_LOGGING.get()) {
            LOGGER.info(message, args);
        }
    }

    // Forge may still be rewriting the config file during setup, so this waits until a world is running.
    @SubscribeEvent
    public void onServerStarted(final ServerStartedEvent event) {
        warnAboutUnknownItems("moddedToolWhitelist", StacksmithConfig.MODDED_TOOL_WHITELIST.get());
        warnAboutUnknownItems("moddedToolBlacklist", StacksmithConfig.MODDED_TOOL_BLACKLIST.get());
    }

    private static void warnAboutUnknownItems(final String option, final List<? extends String> ids) {
        for (String id : ids) {
            boolean known = id.endsWith(":*")
                ? ModList.get().isLoaded(id.substring(0, id.length() - 2))
                : BuiltInRegistries.ITEM.containsKey(new ResourceLocation(id));
            if (!known) {
                LOGGER.warn("{} in the Stacksmith config lists {}, which isn't in this game. Check the spelling, or ignore this if the mod was removed.", option, id);
            }
        }
    }
}
