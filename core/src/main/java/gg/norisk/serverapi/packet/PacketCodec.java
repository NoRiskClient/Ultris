package gg.norisk.serverapi.packet;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.module.SimpleModule;
import gg.norisk.serverapi.packet.protocol.ProtocolVersion;
import org.msgpack.jackson.dataformat.MessagePackFactory;

import java.awt.Color;
import java.io.IOException;
import java.io.UncheckedIOException;

public final class PacketCodec {

    private static final ObjectMapper MAPPER = new ObjectMapper(new MessagePackFactory())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL, true)
            .registerModule(new SimpleModule()
                    .addSerializer(Color.class, new ColorSerializer())
                    .addDeserializer(Color.class, new ColorDeserializer()));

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

    private static final class ColorSerializer extends JsonSerializer<Color> {
        @Override
        public void serialize(Color color, JsonGenerator generator, SerializerProvider provider) throws IOException {
            generator.writeStartObject();
            generator.writeNumberField("r", color.getRed());
            generator.writeNumberField("g", color.getGreen());
            generator.writeNumberField("b", color.getBlue());
            generator.writeEndObject();
        }
    }

    private static final class ColorDeserializer extends JsonDeserializer<Color> {
        @Override
        public Color deserialize(JsonParser parser, DeserializationContext context) throws IOException {
            JsonNode node = parser.readValueAsTree();
            return new Color(node.path("r").asInt(255), node.path("g").asInt(255), node.path("b").asInt(255));
        }
    }
}
