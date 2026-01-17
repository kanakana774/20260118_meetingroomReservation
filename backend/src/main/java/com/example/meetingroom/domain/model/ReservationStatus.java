package com.example.meetingroom.domain.model;

/**
 * 会議室の予約可能状態を表すEnum
 */
public enum ReservationStatus {
    AVAILABLE("予約可能"),
    UNDER_MAINTENANCE("メンテナンス中"),
    CLOSED("閉鎖中");

    private final String displayName;

    ReservationStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * 予約可能かどうかを判定
     * @return 予約可能な場合true
     */
    public boolean canBeReserved() {
        return this == AVAILABLE;
    }
}
