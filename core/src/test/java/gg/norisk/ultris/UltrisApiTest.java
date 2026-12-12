package gg.norisk.ultris;

import gg.norisk.ultris.packet.Packet;
import gg.norisk.ultris.packet.PacketCodec;
import gg.norisk.ultris.packet.PacketRegistry;
import gg.norisk.ultris.packet.c2s.HandshakeResponsePacket;
import gg.norisk.ultris.packet.c2s.InputbarResponsePacket;
import gg.norisk.ultris.packet.c2s.InstalledModsResponsePacket;
import gg.norisk.ultris.packet.c2s.ScreenActionPacket;
import gg.norisk.ultris.packet.c2s.PlayerActionPacket;
import gg.norisk.ultris.packet.model.PlayerAction;
import gg.norisk.ultris.packet.model.TeamMember;
import gg.norisk.ultris.packet.s2c.BorderPacket;
import gg.norisk.ultris.packet.s2c.CooldownPacket;
import gg.norisk.ultris.packet.s2c.GlowPacket;
import gg.norisk.ultris.packet.s2c.GlowResetPacket;
import gg.norisk.ultris.packet.s2c.PacketEnrichmentPacket;
import gg.norisk.ultris.packet.s2c.ServerRulesPacket;
import gg.norisk.ultris.packet.s2c.TeamPacket;
import gg.norisk.ultris.packet.s2c.WaypointPacket;
import gg.norisk.ultris.packet.s2c.MarkerRemovePacket;
import gg.norisk.ultris.packet.s2c.MarkerResetPacket;
import gg.norisk.ultris.packet.s2c.WheelRemovePacket;
import gg.norisk.ultris.packet.s2c.WheelResetPacket;
import gg.norisk.ultris.packet.model.InstalledMod;
import gg.norisk.ultris.packet.model.ModType;
import gg.norisk.ultris.packet.model.UiElementType;
import gg.norisk.ultris.packet.model.UiElement;
import gg.norisk.ultris.packet.model.UiAlign;
import gg.norisk.ultris.packet.model.ScreenAnchor;
import gg.norisk.ultris.packet.model.Coordinates;
import gg.norisk.ultris.packet.model.Dimension;
import gg.norisk.ultris.packet.model.ToastType;
import gg.norisk.ultris.packet.s2c.MarkerPacket;
import gg.norisk.ultris.packet.s2c.ModuleActivatePacket;
import gg.norisk.ultris.packet.s2c.HandshakePacket;
import gg.norisk.ultris.packet.s2c.InputbarPacket;
import gg.norisk.ultris.packet.s2c.InstalledModsPacket;
import gg.norisk.ultris.packet.s2c.ToastPacket;
import gg.norisk.ultris.packet.s2c.ScreenPacket;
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
import java.util.concurrent.TimeUnit;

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
        assertEquals(38, PacketRegistry.types().size());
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
        api.handleMessage(uuid, fromClient(null, new HandshakeResponsePacket(1, "3.0.0", "1.21.11", "fabric", false)));

        assertTrue(isNrcFuture.get());
        assertTrue(playerFuture.get().isPresent());
        assertEquals("fabric", playerFuture.get().get().handshake().loader());
    }

    @Test
    void handshakeRejectsUnsupportedProtocolSilently() throws Exception {
        int before = sent.size();
        CompletableFuture<Boolean> isNrcFuture = api.isNrcPlayer(uuid);
        api.handleMessage(uuid, fromClient(null, new HandshakeResponsePacket(99, "9.9.9", "1.21.11", "fabric", false)));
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
        api.handleMessage(uuid, fromClient(null, new HandshakeResponsePacket(1, "3.0.0", "1.21.11", "fabric", false)));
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
        api.handleMessage(uuid, fromClient(null, new HandshakeResponsePacket(1, "3.0.0", "1.8.9", "forge", false)));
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
    void modsAreRequestedFromTheClient() throws Exception {
        api.handleMessage(uuid, fromClient(null, new HandshakeResponsePacket(1, "3.0.0", "1.21.11", "fabric", false)));
        NrcPlayer player = api.getNrcPlayer(uuid).get().orElseThrow();

        CompletableFuture<List<InstalledMod>> mods = player.mods();
        PacketCodec.Envelope request = PacketCodec.decode(sent.get(sent.size() - 1));
        assertEquals("installed_mods", request.type());
        assertInstanceOf(InstalledModsPacket.class, request.data());
        assertFalse(mods.isDone());

        InstalledMod sodium = new InstalledMod("sodium", "Sodium", "0.6.0", ModType.EXTERNAL);
        api.handleMessage(uuid, fromClient(request.id(), new InstalledModsResponsePacket(List.of(sodium))));

        assertEquals(List.of(sodium), mods.get(1, TimeUnit.SECONDS));
    }

    @Test
    void unknownEnumValuesDecodeAsNullInsteadOfDroppingThePacket() throws Exception {
        ObjectMapper mapper = new ObjectMapper(new MessagePackFactory());
        byte[] bytes = mapper.writeValueAsBytes(Map.of(
                "type", "installed_mods_response",
                "data", Map.of("mods", List.of(Map.of("id", "x", "name", "X", "version", "1", "type", "QUILT_SOMETHING", "extra", 1)))));
        InstalledModsResponsePacket packet = assertInstanceOf(InstalledModsResponsePacket.class, PacketCodec.decode(bytes).data());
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
                .image("https://example.com/banner.webp", 200, 50)
                .build();
        assertEquals(List.of(UiElementType.TEXT, UiElementType.INPUT, UiElementType.BUTTON, UiElementType.IMAGE),
                screen.elements().stream().map(element -> element.type()).toList());
        assertEquals(screen, PacketCodec.decode(PacketCodec.encode(null, screen)).data());
        assertThrows(IllegalArgumentException.class, () -> ScreenPacket.builder("x").button("a", "A").input("a", "", 1));
        assertThrows(IllegalArgumentException.class, () -> ScreenPacket.builder("x").image("http://example.com/a.webp", 10, 10));

        ScreenActionPacket action = new ScreenActionPacket("shop", "buy", Map.of("amount", "2"), false, null);
        assertEquals(action, PacketCodec.decode(PacketCodec.encode(null, action)).data());
    }

    @Test
    void nrcPlusComesFromTheHandshakeAndDefaultsToFalseForOldClients() throws Exception {
        api.handleMessage(uuid, fromClient(null, new HandshakeResponsePacket(1, "3.0.0", "1.21.11", "fabric", true)));
        assertTrue(api.getNrcPlayer(uuid).get().orElseThrow().hasNrcPlus());

        ObjectMapper mapper = new ObjectMapper(new MessagePackFactory());
        byte[] old = mapper.writeValueAsBytes(Map.of(
                "type", "handshake_response",
                "data", Map.of("protocolVersion", 1, "clientVersion", "3.0.0", "minecraftVersion", "1.21.11", "loader", "fabric")));
        HandshakeResponsePacket response = assertInstanceOf(HandshakeResponsePacket.class, PacketCodec.decode(old).data());
        assertFalse(response.nrcPlus());
    }

    @Test
    void featurePacketsRoundtrip() throws Exception {
        List<Packet> packets = List.of(
                new GlowPacket(UUID.randomUUID(), new Color(255, 0, 0)),
                new GlowResetPacket(),
                new WheelRemovePacket("Spawn"),
                new WheelResetPacket(),
                new MarkerRemovePacket(new Coordinates(1, 64, 2), Dimension.NETHER),
                new MarkerResetPacket(),
                new CooldownPacket("pearl", "Ender Pearl", 15_000, "minecraft:ender_pearl"),
                new WaypointPacket("base", "Base", new Coordinates(1, 64, 2), Dimension.OVERWORLD, new Color(0, 255, 0)),
                new TeamPacket(List.of(new TeamMember(UUID.randomUUID(), "Steve", new Color(0, 0, 255), null))),
                new ServerRulesPacket(1.0, true),
                new ServerRulesPacket(null, false),
                new PacketEnrichmentPacket(true),
                new BorderPacket("arena", Dimension.OVERWORLD, new Coordinates(-50, 0, -50), new Coordinates(50, 0, 50), new Color(255, 85, 85)),
                new PlayerActionPacket(PlayerAction.ATTACK, UUID.randomUUID(), 2.9, new Coordinates(0, 64, 0), 90f, 10f, false, true));
        for (Packet packet : packets) {
            assertEquals(packet, PacketCodec.decode(PacketCodec.encode(null, packet)).data());
        }
        assertEquals("packet_enrichment", PacketRegistry.typeOf(PacketEnrichmentPacket.class));
        assertEquals("glow_reset", PacketRegistry.typeOf(GlowResetPacket.class));
    }

    @Test
    void screenWithPagesRowsAndEveryElementType() throws Exception {
        ScreenPacket screen = ScreenPacket.builder("shop")
                .title("Shop")
                .width(320)
                .anchor(ScreenAnchor.LEFT)
                .gap(4)
                .page("items", "Items", page -> page
                        .row(row -> row.item("minecraft:diamond", "Diamond").text("Diamond - 50 coins").button("buy_diamond", "Buy"))
                        .slider("amount", "Amount", 1, 64, 1, 1)
                        .dropdown("payment", List.of("Coins", "Gems"), "Coins")
                        .checkbox("gift", "Gift wrap", false)
                        .progress(0.4, "Daily limit")
                        .divider("More")
                        .navigate("Settings", "settings").align(UiAlign.RIGHT).fixedWidth(80))
                .page("settings", "Settings", page -> page
                        .row(UiAlign.LEFT, 8, row -> row.text("Left"))
                        .input("nick", "Nickname", 16, "Steve")
                        .spacer(6)
                        .navigate("Back", "items"))
                .build();
        assertEquals(2, screen.pages().size());
        assertTrue(screen.elements().isEmpty());
        assertEquals(UiElementType.ROW, screen.pages().get(0).elements().get(0).type());
        assertEquals(3, screen.pages().get(0).elements().get(0).children().size());
        UiElement settings = screen.pages().get(0).elements().get(screen.pages().get(0).elements().size() - 1);
        assertEquals(UiAlign.RIGHT, settings.align());
        assertEquals(80, settings.width());
        assertEquals(UiAlign.LEFT, screen.pages().get(1).elements().get(0).align());
        assertEquals(ScreenAnchor.LEFT, screen.anchor());
        assertEquals(screen, PacketCodec.decode(PacketCodec.encode(null, screen)).data());

        assertThrows(IllegalStateException.class, () -> ScreenPacket.builder("x").page("a", "A", page -> page.navigate("Go", "missing")).build());
        assertThrows(IllegalStateException.class, () -> ScreenPacket.builder("x").text("loose").page("a", "A", page -> page.text("t")).build());
        assertThrows(IllegalArgumentException.class, () -> ScreenPacket.builder("x")
                .page("a", "A", page -> page.button("same", "A"))
                .page("b", "B", page -> page.row(row -> row.button("same", "B"))));
        assertThrows(IllegalArgumentException.class, () -> ScreenPacket.builder("x").dropdown("d", List.of("a"), "b"));
        assertThrows(IllegalStateException.class, () -> ScreenPacket.builder("x").align(UiAlign.LEFT));

        ScreenActionPacket action = new ScreenActionPacket("shop", "buy_diamond", Map.of("amount", "3", "gift", "true"), false, "items");
        assertEquals(action, PacketCodec.decode(PacketCodec.encode(null, action)).data());
    }
}
