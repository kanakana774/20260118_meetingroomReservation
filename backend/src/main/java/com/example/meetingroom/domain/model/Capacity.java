package com.example.meetingroom.domain.model;

/**
 * 会議室の収容人数を表す値オブジェクト
 */
public record Capacity(int value) {

    private static final int MIN_CAPACITY = 1;
    private static final int MAX_CAPACITY = 300;

    public Capacity {
        if (value < MIN_CAPACITY || value > MAX_CAPACITY) {
            throw new IllegalArgumentException(
                "収容人数は1人以上300人以内である必要があります (指定値: " + value + ")"
            );
        }
    }
}
