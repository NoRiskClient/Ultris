package gg.norisk.serverapi;

import java.util.UUID;

public interface Platform {

    void send(UUID player, byte[] data);

    void warn(String message);
}
