package gg.norisk.serverapi.packet.s2c;

import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.model.Module;

import java.util.List;

/**
 * Lifts a server lock from client modules, for example after a minigame round ended. Each
 * module goes back to the player's own setting, it is not switched on by force.
 *
 * @param modules modules to unlock
 */
@NrcPacket
public record ModuleActivatePacket(List<Module> modules) implements Packet {
}
