package com.example.meetingroom.domain.model;

/**
 * 会議室の場所・フロア情報を表す値オブジェクト
 */
public record Location(String value) {

    public Location {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("場所は必須です");
        }
        value = value.trim();
    }
}
