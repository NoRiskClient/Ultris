package gg.norisk.ultris;

import java.util.UUID;

public interface Platform {
    void send(UUID player, byte[] data);
}
