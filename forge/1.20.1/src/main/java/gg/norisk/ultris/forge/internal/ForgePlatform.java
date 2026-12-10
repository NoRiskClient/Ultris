package gg.norisk.ultris.forge.internal;

import gg.norisk.ultris.Platform;
import gg.norisk.ultris.UltrisApi;
import io.netty.buffer.Unpooled;
import lombok.RequiredArgsConstructor;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.event.EventNetworkChannel;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.UUID;
import java.util.function.Consumer;

@RequiredArgsConstructor
public final class ForgePlatform implements Platform {

    public static final ResourceLocation CHANNEL = ResourceLocation.tryParse(UltrisApi.CHANNEL);

    private final EventNetworkChannel channel;

    @Override
    public void send(UUID uuid, byte[] data) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || uuid == null || data == null) {
            return;
        }
        ServerPlayer player = server.getPlayerList().getPlayer(uuid);
        if (player != null && channelRegistered(player)) {
            player.connection.send(new ClientboundCustomPayloadPacket(CHANNEL, new FriendlyByteBuf(Unpooled.wrappedBuffer(data))));
        }
    }

    public boolean channelRegistered(ServerPlayer player) {
        return channel.isRemotePresent(player.connection.connection);
    }

    public Consumer<NetworkEvent> receiver(UltrisApi api) {
        return event -> {
            if (!(event instanceof NetworkEvent.ClientCustomPayloadEvent)) {
                return;
            }
            NetworkEvent.Context context = event.getSource().get();
            ServerPlayer player = context.getSender();
            FriendlyByteBuf payload = event.getPayload();
            if (player != null && payload != null) {
                byte[] bytes = new byte[payload.readableBytes()];
                payload.readBytes(bytes);
                UUID uuid = player.getUUID();
                context.enqueueWork(() -> api.handleMessage(uuid, bytes));
            }
            context.setPacketHandled(true);
        };
    }
}
