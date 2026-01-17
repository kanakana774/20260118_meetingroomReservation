package com.example.meetingroom.application.dto;

import com.example.meetingroom.domain.model.Equipment;
import com.example.meetingroom.domain.model.MeetingRoom;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * 会議室情報のレスポンスDTO
 * <p>
 * アプリケーション層からプレゼンテーション層へのデータ転送用。
 * ドメインモデルから変換するstaticファクトリーメソッドを提供。
 */
public record MeetingRoomResponse(
        String id,
        String name,
        int capacity,
        String location,
        Set<String> equipment,
        String status,
        boolean canBeReserved  // ドメインロジックの結果も含める
) {
    /**
     * ドメインモデルからDTOを生成
     *
     * @param meetingRoom ドメインモデル
     * @return レスポンスDTO
     */
    public static MeetingRoomResponse from(MeetingRoom meetingRoom) {
        return new MeetingRoomResponse(
                meetingRoom.getId().value(),
                meetingRoom.getName().value(),
                meetingRoom.getCapacity().value(),
                meetingRoom.getLocation().value(),
                meetingRoom.getEquipment().stream()
                        .map(Equipment::name)
                        .collect(Collectors.toSet()),
                meetingRoom.getStatus().name(),
                meetingRoom.canBeReserved()
        );
    }
}
