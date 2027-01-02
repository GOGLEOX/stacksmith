package com.gogleox.stacksmith.client;

import com.gogleox.stacksmith.StacksmithMod;
import com.gogleox.stacksmith.network.ServerSettings;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = StacksmithMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class StacksmithClientConnection {
    private StacksmithClientConnection() {
    }

    // Runs before the server can send anything. Needed for proxies, which switch servers without a logout.
    @SubscribeEvent
    public static void onLoggingIn(final ClientPlayerNetworkEvent.LoggingIn event) {
        ServerSettings.forget();
    }

    @SubscribeEvent
    public static void onLoggingOut(final ClientPlayerNetworkEvent.LoggingOut event) {
        ServerSettings.forget();
    }
}
