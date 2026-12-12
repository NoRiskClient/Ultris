package gg.norisk.ultris.packet.s2c;

import gg.norisk.ultris.packet.Packet;
import gg.norisk.ultris.packet.model.TeamMember;

import java.util.List;

/**
 * Replaces the player's team. Teammates get a coloured marker over their head that stays visible through walls, and at their last known location while out of render distance. Resend it to update locations.
 *
 * @param members every teammate, an empty list clears the team
 */
@NrcPacket
public record TeamPacket(List<TeamMember> members) implements Packet {
}
