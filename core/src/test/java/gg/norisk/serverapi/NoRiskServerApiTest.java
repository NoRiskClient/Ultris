package gg.norisk.serverapi;

import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.PacketCodec;
import gg.norisk.serverapi.packet.PacketRegistry;
import gg.norisk.serverapi.packet.c2s.HandshakeResponsePacket;
import gg.norisk.serverapi.packet.c2s.InputbarResponsePacket;
import gg.norisk.serverapi.packet.model.Coordinates;
import gg.norisk.serverapi.packet.model.Dimension;
import gg.norisk.serverapi.packet.model.ToastType;
import gg.norisk.serverapi.packet.s2c.BeaconBeamPacket;
import gg.norisk.serverapi.packet.s2c.HandshakePacket;
import gg.norisk.serverapi.packet.s2c.InputbarPacket;
import gg.norisk.serverapi.packet.s2c.ToastPacket;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NoRiskServerApiTest {

    private final List<byte[]> sent = new ArrayList<>();
    private final NoRiskServerApi api = NoRiskServerApi.create((player, data) -> sent.add(data));
    private final UUID uuid = UUID.randomUUID();

    private Packet lastSent() throws Exception {
        return PacketCodec.decode(sent.get(sent.size() - 1)).data();
    }

    private byte[] fromClient(String id, Packet packet) {
        return PacketCodec.encode(id, packet);
    }

    @Test
    void builtInPacketsAreRegisteredWithoutClasspathScanning() {
        assertEquals(10, PacketRegistry.types().size());
        assertEquals("handshake_response", PacketRegistry.typeOf(HandshakeResponsePacket.class));
        assertEquals("beacon_beam", PacketRegistry.typeOf(BeaconBeamPacket.class));
    }

    @Test
    void handshakeAcceptsSupportedProtocol() throws Exception {
        api.handleChannelRegistered(uuid);
        HandshakePacket handshake = assertInstanceOf(HandshakePacket.class, lastSent());
        assertEquals(1, handshake.protocolVersion());
        assertEquals(List.of(1), handshake.supportedProtocolVersions());
        assertEquals("1.0.0", handshake.apiVersion());

        CompletableFuture<Optional<NrcPlayer>> playerFuture = api.getNrc(uuid);
        CompletableFuture<Boolean> isNrcFuture = api.isNrc(uuid);
        api.handleMessage(uuid, fromClient(null, new HandshakeResponsePacket(1, "3.0.0", "1.21.11", "fabric")));

        assertTrue(api.isNrcPlayer(uuid));
        assertTrue(isNrcFuture.get());
        assertTrue(playerFuture.get().isPresent());
        assertEquals("fabric", playerFuture.get().get().handshake().loader());
        assertEquals("fabric", api.player(uuid).orElseThrow().handshake().loader());
    }

    @Test
    void handshakeRejectsUnsupportedProtocolSilently() throws Exception {
        int before = sent.size();
        CompletableFuture<Boolean> isNrcFuture = api.isNrc(uuid);
        api.handleMessage(uuid, fromClient(null, new HandshakeResponsePacket(99, "9.9.9", "1.21.11", "fabric")));
        assertFalse(api.isNrcPlayer(uuid));
        assertFalse(isNrcFuture.get());
        assertEquals(before, sent.size());
    }

    @Test
    void handshakeTimeoutResolvesToEmpty() throws Exception {
        UUID nonNrcUuid = UUID.randomUUID();
        CompletableFuture<Optional<NrcPlayer>> future = api.getNrc(nonNrcUuid, java.time.Duration.ofMillis(50));
        CompletableFuture<Boolean> isNrc = api.isNrc(nonNrcUuid, java.time.Duration.ofMillis(50));
        assertTrue(future.get().isEmpty());
        assertFalse(isNrc.get());
    }

    @Test
    void quitBeforeHandshakeResolvesToEmpty() throws Exception {
        UUID quittingUuid = UUID.randomUUID();
        CompletableFuture<Optional<NrcPlayer>> future = api.getNrc(quittingUuid);
        CompletableFuture<Boolean> isNrc = api.isNrc(quittingUuid);
        api.handleQuit(quittingUuid);
        assertTrue(future.get().isEmpty());
        assertFalse(isNrc.get());
    }

    @Test
    void getNrcForAlreadyHandshakedPlayerReturnsCompletedFuture() throws Exception {
        api.handleMessage(uuid, fromClient(null, new HandshakeResponsePacket(1, "3.0.0", "1.21.11", "fabric")));
        assertTrue(api.getNrc(uuid).get().isPresent());
        assertTrue(api.isNrc(uuid).get());
    }

    @Test
    void ignoresPacketsBeforeHandshakeAndMalformedBytes() {
        List<Packet> received = new ArrayList<>();
        api.on(InputbarResponsePacket.class, (p, packet) -> received.add(packet));
        api.handleMessage(uuid, fromClient(null, new InputbarResponsePacket("x", false)));
        api.handleMessage(uuid, new byte[]{1, 2, 3});
        assertTrue(received.isEmpty());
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

        player.send(new ToastPacket("Hi", "There", true, true, uuid, ToastType.SUCCESS));
        ToastPacket toast = assertInstanceOf(ToastPacket.class, lastSent());
        assertEquals(uuid, toast.playerUUID());
        assertNull(PacketCodec.decode(sent.get(sent.size() - 1)).id());

        api.handleQuit(uuid);
        assertFalse(api.isNrcPlayer(uuid));
    }

    @Test
    void beaconBeamUsesCompactWireShape() throws Exception {
        BeaconBeamPacket packet = new BeaconBeamPacket(new Coordinates(1.5, 64, -3), Dimension.NETHER, new Color(85, 212, 255));
        byte[] bytes = PacketCodec.encode(null, packet);
        String wire = new String(bytes, StandardCharsets.ISO_8859_1);
        assertTrue(wire.contains("coordinates"));
        assertFalse(wire.contains("colorSpace"));
        assertEquals(packet, PacketCodec.decode(bytes).data());
    }
}
