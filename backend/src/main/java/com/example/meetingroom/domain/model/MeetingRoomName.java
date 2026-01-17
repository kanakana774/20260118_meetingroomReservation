package com.example.meetingroom.domain.model;

/**
 * 会議室名を表す値オブジェクト
 */
public record MeetingRoomName(String value) {

    private static final int MAX_LENGTH = 50;

    public MeetingRoomName {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("会議室名は必須です");
        }
        value = value.trim();
        if (value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("会議室名は50文字以内である必要があります");
        }
    }
}
