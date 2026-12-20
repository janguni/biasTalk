package com.example.biasTalk.enums;

import java.util.Arrays;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum FanChatEntryStatus {
    APPLIED("신청"),
    CANCEL("취소 ")
    ;

    private final String description;

    /**
     * 코드값으로 Enum 찾기 (필요 시 사용)
     */
    public static FanChatEntryStatus fromName(String name) {
        return Arrays.stream(FanChatEntryStatus.values())
                .filter(v -> v.name().equals(name))
                .findAny()
                .orElseThrow(() -> new IllegalArgumentException("Unknown FanChatEntryStatus: " + name));
    }
}
