package gg.norisk.serverapi.packet.protocol;

import java.util.Arrays;
import java.util.List;

public enum ProtocolVersion {
    V1(1);

    private final int number;

    ProtocolVersion(int number) {
        this.number = number;
    }

    public int number() {
        return number;
    }

    public static ProtocolVersion of(int number) {
        return Arrays.stream(values()).filter(version -> version.number == number).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported protocol version " + number));
    }

    public static List<Integer> supportedNumbers() {
        return Arrays.stream(values()).map(ProtocolVersion::number).toList();
    }
}
