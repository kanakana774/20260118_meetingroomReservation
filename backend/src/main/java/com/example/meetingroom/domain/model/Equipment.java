package com.example.meetingroom.domain.model;

/**
 * 会議室の設備を表すEnum
 */
public enum Equipment {
    PROJECTOR("プロジェクター"),
    WHITEBOARD("ホワイトボード"),
    VIDEO_CONFERENCE("TV会議システム"),
    MONITOR("モニター"),
    SPEAKERS("スピーカー");

    private final String displayName;

    Equipment(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
