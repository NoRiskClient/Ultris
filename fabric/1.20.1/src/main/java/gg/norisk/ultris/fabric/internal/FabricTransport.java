package gg.norisk.ultris.fabric.internal;

import gg.norisk.ultris.UltrisApi;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

public final class FabricTransport {

    private static final ResourceLocation CHANNEL = ResourceLocation.tryParse(UltrisApi.CHANNEL);

    private FabricTransport() {
    }

    public static void register(UltrisApi api) {
        ServerPlayNetworking.registerGlobalReceiver(CHANNEL, (server, player, handler, buf, responseSender) -> {
            byte[] bytes = new byte[buf.readableBytes()];
            buf.readBytes(bytes);
            UUID uuid = player.getUUID();
            server.execute(() -> api.handleMessage(uuid, bytes));
        });
    }

    public static void send(ServerPlayer player, byte[] data) {
        ServerPlayNetworking.send(player, CHANNEL, new FriendlyByteBuf(Unpooled.wrappedBuffer(data)));
    }
}
