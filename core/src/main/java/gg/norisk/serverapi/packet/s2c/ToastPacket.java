package gg.norisk.serverapi.packet.s2c;

import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.model.ToastType;

import java.util.UUID;

public record ToastPacket(boolean progressBar, String header, String content, boolean playerHead, UUID playerUUID, ToastType toastType) implements Packet {
}
