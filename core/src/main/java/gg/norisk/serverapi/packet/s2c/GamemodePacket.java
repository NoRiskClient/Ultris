package gg.norisk.serverapi.packet.s2c;

import gg.norisk.serverapi.packet.Packet;

public record GamemodePacket(String gamemode) implements Packet {
}
