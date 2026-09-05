package gg.norisk.serverapi.packet.s2c;

import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.model.ToastType;

import java.util.UUID;

/**
 * Shows a toast notification in the top right corner of the client.
 *
 * @param progressBar whether to render a draining progress bar under the text
 * @param header      title line
 * @param content     body line
 * @param playerHead  whether to render a player head as the icon
 * @param playerUUID  whose head to render, may be {@code null} when {@code playerHead} is false
 * @param toastType   colour scheme of the toast
 */
public record ToastPacket(boolean progressBar, String header, String content, boolean playerHead, UUID playerUUID, ToastType toastType) implements Packet {
}
