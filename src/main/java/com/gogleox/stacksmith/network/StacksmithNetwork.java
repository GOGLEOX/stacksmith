package com.gogleox.stacksmith.network;

import com.gogleox.stacksmith.StacksmithMod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = StacksmithMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class StacksmithNetwork {
    // Any version is accepted, and so is none: 1.0.0 had no channel and must still be able to connect.
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(StacksmithMod.MOD_ID, "settings"),
        () -> "1",
        version -> true,
        version -> true
    );

    private StacksmithNetwork() {
    }

    public static void register() {
        CHANNEL.registerMessage(
            0,
            SettingsMessage.class,
            (message, buffer) -> buffer.writeNbt(message.settings()),
            SettingsMessage::read,
            StacksmithNetwork::receive,
            Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(final PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            send(player);
        }
    }

    public static void onConfigReloaded(final ModConfigEvent.Reloading event) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            server.execute(() -> server.getPlayerList().getPlayers().forEach(StacksmithNetwork::send));
        }
    }

    private static void send(final ServerPlayer player) {
        // The host of a world shares its settings with the server already.
        if (!player.connection.connection.isMemoryConnection() && CHANNEL.isRemotePresent(player.connection.connection)) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SettingsMessage(ServerSettings.write()));
        }
    }

    private static void receive(final SettingsMessage message, final Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> ServerSettings.use(message.settings()));
        context.get().setPacketHandled(true);
    }

    private record SettingsMessage(CompoundTag settings) {
        static SettingsMessage read(final FriendlyByteBuf buffer) {
            return new SettingsMessage(Objects.requireNonNullElseGet(buffer.readNbt(), CompoundTag::new));
        }
    }
}
