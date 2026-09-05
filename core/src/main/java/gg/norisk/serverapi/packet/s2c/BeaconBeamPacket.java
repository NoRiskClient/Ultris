package gg.norisk.serverapi.packet.s2c;

import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.model.Dimension;
import gg.norisk.serverapi.packet.model.RGBColor;
import gg.norisk.serverapi.packet.model.XYZ;

public record BeaconBeamPacket(XYZ xyz, Dimension dimension, RGBColor color) implements Packet {
}
