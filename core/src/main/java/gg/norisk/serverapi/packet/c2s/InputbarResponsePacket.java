package gg.norisk.serverapi.packet.c2s;

import gg.norisk.serverapi.packet.Packet;

public record InputbarResponsePacket(String input, boolean canceled) implements Packet {
}
