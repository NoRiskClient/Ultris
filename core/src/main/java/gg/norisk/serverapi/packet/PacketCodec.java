package gg.norisk.serverapi.packet;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.msgpack.jackson.dataformat.MessagePackFactory;
import gg.norisk.serverapi.packet.protocol.ProtocolVersion;

import java.io.IOException;
import java.io.UncheckedIOException;

public final class PacketCodec {

    private static final ObjectMapper MAPPER = new ObjectMapper(new MessagePackFactory())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private PacketCodec() {
    }

    public record Envelope(String type, String id, Packet data) {
    }

    public static byte[] encode(String requestId, Packet packet) {
        return encode(requestId, packet, ProtocolVersion.V1);
    }

    public static byte[] encode(String requestId, Packet packet, ProtocolVersion version) {
        try {
            return MAPPER.writeValueAsBytes(new Envelope(PacketRegistry.typeOf(packet.getClass()), requestId, packet));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static Envelope decode(byte[] bytes) throws IOException {
        return decode(bytes, ProtocolVersion.V1);
    }

    public static Envelope decode(byte[] bytes, ProtocolVersion version) throws IOException {
        JsonNode node = MAPPER.readTree(bytes);
        String type = node.path("type").asText(null);
        if (type == null) {
            throw new IOException("missing 'type'");
        }
        Class<? extends Packet> packetClass = PacketRegistry.classOf(type);
        if (packetClass == null) {
            throw new IOException("unknown packet type '" + type + "'");
        }
        JsonNode data = node.path("data");
        Packet packet = MAPPER.treeToValue(data.isObject() ? data : MAPPER.createObjectNode(), packetClass);
        return new Envelope(type, node.path("id").asText(null), packet);
    }
}
