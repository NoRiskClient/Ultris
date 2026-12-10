package gg.norisk.serverapi;

import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.PacketCodec;
import gg.norisk.serverapi.packet.PacketRegistry;
import gg.norisk.serverapi.packet.c2s.HandshakeResponsePacket;
import gg.norisk.serverapi.packet.c2s.InputbarResponsePacket;
import gg.norisk.serverapi.packet.c2s.InstalledModsPacket;
import gg.norisk.serverapi.packet.c2s.ScreenActionPacket;
import gg.norisk.serverapi.packet.model.InstalledMod;
import gg.norisk.serverapi.packet.model.ModType;
import gg.norisk.serverapi.packet.model.UiElementType;
import gg.norisk.serverapi.packet.model.Coordinates;
import gg.norisk.serverapi.packet.model.Dimension;
import gg.norisk.serverapi.packet.model.ToastType;
import gg.norisk.serverapi.packet.s2c.MarkerPacket;
import gg.norisk.serverapi.packet.s2c.ModuleActivatePacket;
import gg.norisk.serverapi.packet.s2c.HandshakePacket;
import gg.norisk.serverapi.packet.s2c.InputbarPacket;
import gg.norisk.serverapi.packet.s2c.ToastPacket;
import gg.norisk.serverapi.packet.s2c.ScreenPacket;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.msgpack.jackson.dataformat.MessagePackFactory;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UltrisApiTest {

    private final List<byte[]> sent = new ArrayList<>();
    private final UltrisApi api = UltrisApi.create((player, data) -> sent.add(data));
    private final UUID uuid = UUID.randomUUID();

    private Packet lastSent() throws Exception {
        return PacketCodec.decode(sent.get(sent.size() - 1)).data();
    }

    private byte[] fromClient(String id, Packet packet) {
        return PacketCodec.encode(id, packet);
    }

    @Test
    void builtInPacketsAreRegisteredWithoutClasspathScanning() {
        assertEquals(17, PacketRegistry.types().size());
        assertEquals("handshake_response", PacketRegistry.typeOf(HandshakeResponsePacket.class));
        assertEquals("marker", PacketRegistry.typeOf(MarkerPacket.class));
        assertEquals("module_activate", PacketRegistry.typeOf(ModuleActivatePacket.class));
    }

    @Test
    void handshakeAcceptsSupportedProtocol() throws Exception {
        api.handleChannelRegistered(uuid);
        HandshakePacket handshake = assertInstanceOf(HandshakePacket.class, lastSent());
        assertEquals(1, handshake.protocolVersion());
        assertEquals(List.of(1), handshake.supportedProtocolVersions());
        assertEquals("1.0.0", handshake.apiVersion());

        CompletableFuture<Optional<NrcPlayer>> playerFuture = api.getNrcPlayer(uuid);
        CompletableFuture<Boolean> isNrcFuture = api.isNrcPlayer(uuid);
        api.handleMessage(uuid, fromClient(null, new HandshakeResponsePacket(1, "3.0.0", "1.21.11", "fabric")));

        assertTrue(isNrcFuture.get());
        assertTrue(playerFuture.get().isPresent());
        assertEquals("fabric", playerFuture.get().get().handshake().loader());
    }

    @Test
    void handshakeRejectsUnsupportedProtocolSilently() throws Exception {
        int before = sent.size();
        CompletableFuture<Boolean> isNrcFuture = api.isNrcPlayer(uuid);
        api.handleMessage(uuid, fromClient(null, new HandshakeResponsePacket(99, "9.9.9", "1.21.11", "fabric")));
        assertFalse(isNrcFuture.get());
        assertEquals(before, sent.size());
    }

    @Test
    void quitBeforeHandshakeResolvesToEmpty() throws Exception {
        UUID quittingUuid = UUID.randomUUID();
        CompletableFuture<Optional<NrcPlayer>> future = api.getNrcPlayer(quittingUuid);
        CompletableFuture<Boolean> isNrc = api.isNrcPlayer(quittingUuid);
        api.handleQuit(quittingUuid);
        assertTrue(future.get().isEmpty());
        assertFalse(isNrc.get());
    }

    @Test
    void getNrcForAlreadyHandshakedPlayerReturnsCompletedFuture() throws Exception {
        api.handleMessage(uuid, fromClient(null, new HandshakeResponsePacket(1, "3.0.0", "1.21.11", "fabric")));
        assertTrue(api.getNrcPlayer(uuid).get().isPresent());
        assertTrue(api.isNrcPlayer(uuid).get());
    }

    @Test
    void ignoresPacketsBeforeHandshakeAndMalformedBytes() {
        List<Packet> received = new ArrayList<>();
        api.onPacket(InputbarResponsePacket.class, (p, packet) -> received.add(packet));
        api.handleMessage(uuid, fromClient(null, new InputbarResponsePacket("x", false)));
        api.handleMessage(uuid, new byte[]{1, 2, 3});
        assertTrue(received.isEmpty());
    }

    @Test
    void requestResponseRoundtripAndEventDispatch() throws Exception {
        api.handleMessage(uuid, fromClient(null, new HandshakeResponsePacket(1, "3.0.0", "1.8.9", "forge")));
        NrcPlayer player = api.getNrcPlayer(uuid).get().orElseThrow();

        CompletableFuture<InputbarResponsePacket> future = player.request(new InputbarPacket("Name?", "", 16), InputbarResponsePacket.class);
        PacketCodec.Envelope envelope = PacketCodec.decode(sent.get(sent.size() - 1));
        assertEquals("inputbar", envelope.type());
        api.handleMessage(uuid, fromClient(envelope.id(), new InputbarResponsePacket("Steve", false)));
        assertEquals("Steve", future.get().input());

        List<InputbarResponsePacket> events = new ArrayList<>();
        api.onPacket(InputbarResponsePacket.class, (p, packet) -> events.add(packet));
        api.handleMessage(uuid, fromClient(null, new InputbarResponsePacket("", true)));
        assertEquals(1, events.size());
        assertTrue(events.get(0).canceled());

        player.send(new ToastPacket("Hi", "There", true, true, uuid, ToastType.SUCCESS));
        ToastPacket toast = assertInstanceOf(ToastPacket.class, lastSent());
        assertEquals(uuid, toast.playerUUID());
        assertNull(PacketCodec.decode(sent.get(sent.size() - 1)).id());

        api.handleQuit(uuid);
        assertFalse(api.isNrcPlayer(uuid).get());
    }

    @Test
    void markerUsesCompactWireShape() throws Exception {
        MarkerPacket packet = new MarkerPacket(new Coordinates(1.5, 64, -3), Dimension.NETHER, new Color(85, 212, 255));
        byte[] bytes = PacketCodec.encode(null, packet);
        String wire = new String(bytes, StandardCharsets.ISO_8859_1);
        assertTrue(wire.contains("coordinates"));
        assertFalse(wire.contains("colorSpace"));
        assertEquals(packet, PacketCodec.decode(bytes).data());
    }

    @Test
    void installedModsAreKeptOnThePlayerUntilQuit() throws Exception {
        api.handleMessage(uuid, fromClient(null, new HandshakeResponsePacket(1, "3.0.0", "1.21.11", "fabric")));
        NrcPlayer player = api.getNrcPlayer(uuid).get().orElseThrow();
        assertTrue(player.mods().isEmpty());

        List<InstalledModsPacket> events = new ArrayList<>();
        api.onPacket(InstalledModsPacket.class, (p, packet) -> events.add(packet));
        InstalledMod sodium = new InstalledMod("sodium", "Sodium", "0.6.0", ModType.EXTERNAL);
        api.handleMessage(uuid, fromClient(null, new InstalledModsPacket(List.of(sodium))));

        assertEquals(List.of(sodium), player.mods());
        assertEquals(1, events.size());

        api.handleQuit(uuid);
        assertTrue(player.mods().isEmpty());
    }

    @Test
    void unknownEnumValuesDecodeAsNullInsteadOfDroppingThePacket() throws Exception {
        ObjectMapper mapper = new ObjectMapper(new MessagePackFactory());
        byte[] bytes = mapper.writeValueAsBytes(Map.of(
                "type", "installed_mods",
                "data", Map.of("mods", List.of(Map.of("id", "x", "name", "X", "version", "1", "type", "QUILT_SOMETHING", "extra", 1)))));
        InstalledModsPacket packet = assertInstanceOf(InstalledModsPacket.class, PacketCodec.decode(bytes).data());
        assertEquals("x", packet.mods().get(0).id());
        assertNull(packet.mods().get(0).type());
    }

    @Test
    void screenBuilderRoundtripsAndRejectsDuplicateIds() throws Exception {
        ScreenPacket screen = ScreenPacket.builder("shop")
                .title("Shop")
                .text("Pick one", new Color(255, 85, 85))
                .input("amount", "How many?", 3)
                .button("buy", "Buy")
                .build();
        assertEquals(List.of(UiElementType.TEXT, UiElementType.INPUT, UiElementType.BUTTON),
                screen.elements().stream().map(element -> element.type()).toList());
        assertEquals(screen, PacketCodec.decode(PacketCodec.encode(null, screen)).data());
        assertThrows(IllegalArgumentException.class, () -> ScreenPacket.builder("x").button("a", "A").input("a", "", 1));

        ScreenActionPacket action = new ScreenActionPacket("shop", "buy", Map.of("amount", "2"), false);
        assertEquals(action, PacketCodec.decode(PacketCodec.encode(null, action)).data());
    }
}
