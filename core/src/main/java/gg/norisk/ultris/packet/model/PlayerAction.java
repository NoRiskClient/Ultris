package gg.norisk.ultris.packet.model;

/**
 * Client action reported by {@link gg.norisk.ultris.packet.c2s.PlayerActionPacket}.
 */
public enum PlayerAction {
    ATTACK,
    CHAT_OPEN,
    CHAT_CLOSE,
    INVENTORY_OPEN,
    INVENTORY_CLOSE
}
