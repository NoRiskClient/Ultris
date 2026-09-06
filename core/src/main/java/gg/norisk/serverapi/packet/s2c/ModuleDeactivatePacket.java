package gg.norisk.serverapi.packet.s2c;

import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.model.Module;

import java.util.List;

/**
 * Disables client modules for as long as the player stays on this server. Useful for
 * modules that would give an unfair advantage in a minigame.
 *
 * @param modules modules to turn off
 */
@NrcPacket
public record ModuleDeactivatePacket(List<Module> modules) implements Packet {
}
