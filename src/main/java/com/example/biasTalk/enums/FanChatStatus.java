package com.example.biasTalk.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum FanChatStatus {
    R("등록"),
    O("진행"),
    C("완료"),
    X("취소"),
    S("일시정지");

    private final String description;

    /**
     * 코드값으로 Enum 찾기 (필요 시 사용)
     */
    public static FanChatStatus fromName(String name) {
        return Arrays.stream(FanChatStatus.values())
                .filter(v -> v.name().equals(name))
                .findAny()
                .orElseThrow(() -> new IllegalArgumentException("Unknown FanChatStatus: " + name));
    }
}
