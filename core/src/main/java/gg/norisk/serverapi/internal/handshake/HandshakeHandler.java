package gg.norisk.serverapi.internal.handshake;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.NrcPlayer;
import gg.norisk.serverapi.Platform;
import gg.norisk.serverapi.internal.NoRiskServerApiImpl;
import gg.norisk.serverapi.internal.dispatch.PacketDispatcher;
import gg.norisk.serverapi.internal.session.SessionManager;
import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.PacketCodec;
import gg.norisk.serverapi.packet.c2s.HandshakeResponsePacket;
import gg.norisk.serverapi.packet.protocol.ProtocolVersion;
import gg.norisk.serverapi.packet.s2c.HandshakePacket;
import lombok.extern.log4j.Log4j2;

import java.util.UUID;

@Log4j2
public final class HandshakeHandler {
    private final Platform platform;
    private final SessionManager sessions;
    private final PacketDispatcher dispatcher;

    public HandshakeHandler(Platform platform, SessionManager sessions, PacketDispatcher dispatcher) {
        this.platform = platform;
        this.sessions = sessions;
        this.dispatcher = dispatcher;
    }

    public void channelRegistered(UUID uuid) {
        send(uuid, new HandshakePacket(NoRiskServerApi.PROTOCOL_VERSION, NoRiskServerApi.SUPPORTED_PROTOCOL_VERSIONS, NoRiskServerApi.API_VERSION));
    }

    public void handle(UUID uuid, HandshakeResponsePacket handshake, NoRiskServerApiImpl api) {
        if (!NoRiskServerApi.SUPPORTED_PROTOCOL_VERSIONS.contains(handshake.protocolVersion())) {
            log.warn("Rejected " + uuid + " (client " + handshake.clientVersion() + "): unsupported protocol " + handshake.protocolVersion());
            return;
        }

        NrcPlayer player = new NrcPlayer(uuid, handshake, handshake.protocolVersion(), api);
        sessions.join(player, handler -> dispatcher.invoke(() -> handler.accept(player)));
    }

    private void send(UUID uuid, Packet packet) {
        platform.send(uuid, PacketCodec.encode(null, packet, ProtocolVersion.of(NoRiskServerApi.PROTOCOL_VERSION)));
    }
}
