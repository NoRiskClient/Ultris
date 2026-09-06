package gg.norisk.serverapi.packet.protocol;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

import java.util.Arrays;
import java.util.List;

@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum ProtocolVersion {
    V1(1);

    private final int number;

    public static ProtocolVersion of(int number) {
        return Arrays.stream(values()).filter(version -> version.number == number).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported protocol version " + number));
    }

    public static List<Integer> supportedNumbers() {
        return Arrays.stream(values()).map(ProtocolVersion::number).toList();
    }
}
