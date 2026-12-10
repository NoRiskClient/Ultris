package gg.norisk.ultris;

import gg.norisk.ultris.internal.handshake.ChannelPoller;
import gg.norisk.ultris.packet.PacketCodec;
import gg.norisk.ultris.packet.s2c.HandshakePacket;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class ChannelPollerTest {

    private final List<byte[]> sent = new ArrayList<>();
    private final ChannelPoller poller = new ChannelPoller(UltrisApi.create((player, data) -> sent.add(data)));
    private final UUID uuid = UUID.randomUUID();

    @Test
    void sendsHandshakeOnceTheChannelShowsUp() throws Exception {
        poller.join(uuid);
        poller.tick(id -> false);
        assertEquals(0, sent.size());
        poller.tick(id -> true);
        poller.tick(id -> true);
        assertEquals(1, sent.size());
        assertInstanceOf(HandshakePacket.class, PacketCodec.decode(sent.get(0)).data());
    }

    @Test
    void givesUpAfterTheWaitAndOnQuit() {
        poller.join(uuid);
        for (int tick = 0; tick <= ChannelPoller.WAIT_TICKS; tick++) {
            poller.tick(id -> false);
        }
        poller.tick(id -> true);
        UUID quitter = UUID.randomUUID();
        poller.join(quitter);
        poller.quit(quitter);
        poller.tick(id -> true);
        assertEquals(0, sent.size());
    }
}
