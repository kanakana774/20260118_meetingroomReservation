package com.example.meetingroom.domain.exception;

import com.example.meetingroom.domain.model.MeetingRoomId;

/**
 * 会議室が見つからない場合の例外
 */
public class MeetingRoomNotFoundException extends RuntimeException {

    private final MeetingRoomId meetingRoomId;

    public MeetingRoomNotFoundException(MeetingRoomId meetingRoomId) {
        super("会議室が見つかりません: " + meetingRoomId.value());
        this.meetingRoomId = meetingRoomId;
    }

    public MeetingRoomId getMeetingRoomId() {
        return meetingRoomId;
    }
}
