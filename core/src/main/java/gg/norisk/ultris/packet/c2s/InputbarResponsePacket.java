package gg.norisk.ultris.packet.c2s;

import gg.norisk.ultris.packet.Packet;
import gg.norisk.ultris.packet.s2c.NrcPacket;

@NrcPacket
public record InputbarResponsePacket(String input, boolean canceled) implements Packet {
}
