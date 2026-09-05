package gg.norisk.serverapi.packet.s2c;

import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.model.Module;

import java.util.List;

public record ModuleDeactivatePacket(List<Module> modules) implements Packet {
}
