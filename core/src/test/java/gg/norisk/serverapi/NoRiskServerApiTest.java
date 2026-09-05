package gg.norisk.serverapi;

import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.PacketCodec;
import gg.norisk.serverapi.packet.c2s.HandshakeResponsePacket;
import gg.norisk.serverapi.packet.c2s.InputbarResponsePacket;
import gg.norisk.serverapi.packet.model.ToastType;
import gg.norisk.serverapi.packet.s2c.HandshakePacket;
import gg.norisk.serverapi.packet.s2c.InputbarPacket;
import gg.norisk.serverapi.packet.s2c.OutdatedProtocolPacket;
import gg.norisk.serverapi.packet.s2c.ToastPacket;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NoRiskServerApiTest {

    private final List<byte[]> sent = new ArrayList<>();
    private final List<String> warnings = new ArrayList<>();
    private final NoRiskServerApi api = NoRiskServerApi.init(new Platform() {
        @Override
        public void send(UUID player, byte[] data) {
            sent.add(data);
        }

        @Override
        public void warn(String message) {
            warnings.add(message);
        }
    });
    private final UUID uuid = UUID.randomUUID();

    private Packet lastSent() throws Exception {
        return PacketCodec.decode(sent.get(sent.size() - 1)).data();
    }

    private byte[] fromClient(String id, Packet packet) {
        return PacketCodec.encode(id, packet);
    }

    @Test
    void handshakeAcceptsSupportedProtocol() throws Exception {
        api.handleChannelRegistered(uuid);
        HandshakePacket handshake = assertInstanceOf(HandshakePacket.class, lastSent());
        assertEquals(1, handshake.protocolVersion());
        assertEquals(List.of(1), handshake.supportedProtocolVersions());
        assertEquals("1.0.0", handshake.apiVersion());

        List<NrcPlayer> joined = new ArrayList<>();
        api.onJoin(joined::add);
        api.handleMessage(uuid, fromClient(null, new HandshakeResponsePacket(1, "3.0.0", "1.21.11", "fabric")));

        assertTrue(api.isNrcPlayer(uuid));
        assertEquals(1, joined.size());
        assertEquals("fabric", api.player(uuid).orElseThrow().handshake().loader());
    }

    @Test
    void handshakeRejectsUnsupportedProtocol() throws Exception {
        api.handleMessage(uuid, fromClient(null, new HandshakeResponsePacket(99, "9.9.9", "1.21.11", "fabric")));

        assertFalse(api.isNrcPlayer(uuid));
        OutdatedProtocolPacket outdated = assertInstanceOf(OutdatedProtocolPacket.class, lastSent());
        assertEquals(99, outdated.clientProtocolVersion());
        assertEquals(1, outdated.serverProtocolVersion());
        assertEquals(1, warnings.size());
    }

    @Test
    void ignoresPacketsBeforeHandshakeAndMalformedBytes() {
        List<Packet> received = new ArrayList<>();
        api.on(InputbarResponsePacket.class, (p, packet) -> received.add(packet));
        api.handleMessage(uuid, fromClient(null, new InputbarResponsePacket("x", false)));
        api.handleMessage(uuid, new byte[]{1, 2, 3});

        assertTrue(received.isEmpty());
        assertEquals(1, warnings.size());
    }

    @Test
    void requestResponseRoundtripAndEventDispatch() throws Exception {
        api.handleMessage(uuid, fromClient(null, new HandshakeResponsePacket(1, "3.0.0", "1.8.9", "forge")));
        NrcPlayer player = api.player(uuid).orElseThrow();

        CompletableFuture<InputbarResponsePacket> future = player.request(new InputbarPacket("Name?", "", 16), InputbarResponsePacket.class);
        PacketCodec.Envelope envelope = PacketCodec.decode(sent.get(sent.size() - 1));
        assertEquals("inputbar", envelope.type());
        api.handleMessage(uuid, fromClient(envelope.id(), new InputbarResponsePacket("Steve", false)));
        assertEquals("Steve", future.get().input());

        List<InputbarResponsePacket> events = new ArrayList<>();
        api.on(InputbarResponsePacket.class, (p, packet) -> events.add(packet));
        api.handleMessage(uuid, fromClient(null, new InputbarResponsePacket("", true)));
        assertEquals(1, events.size());
        assertTrue(events.get(0).canceled());

        player.send(new ToastPacket(true, "Hi", "There", true, uuid, ToastType.SUCCESS));
        ToastPacket toast = assertInstanceOf(ToastPacket.class, lastSent());
        assertEquals(uuid, toast.playerUUID());
        assertEquals(ToastType.SUCCESS, toast.toastType());
        assertNull(PacketCodec.decode(sent.get(sent.size() - 1)).id());

        api.handleQuit(uuid);
        assertFalse(api.isNrcPlayer(uuid));
    }
}
