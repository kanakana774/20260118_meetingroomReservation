package com.example.meetingroom.domain.model;

/**
 * 会議室IDを表す値オブジェクト
 */
public record MeetingRoomId(String value) {

    public MeetingRoomId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("会議室IDは必須です");
        }
    }
}
