package com.example.meetingroom.application.dto;

import java.util.Set;

/**
 * 会議室作成のリクエストDTO
 * <p>
 * プレゼンテーション層からアプリケーション層へのデータ転送用。
 * 値オブジェクトではなくプリミティブ型と標準型を使用。
 */
public record MeetingRoomRequest(
        String id,
        String name,
        Integer capacity,
        String location,
        Set<String> equipment,  // Enum名をString化 (e.g., "PROJECTOR")
        String status           // Enum名をString化 (e.g., "AVAILABLE")
) {
    /**
     * Compact constructor
     * <p>
     * equipment がnullの場合は空のSetとして扱う
     */
    public MeetingRoomRequest {
        if (equipment == null) {
            equipment = Set.of();
        }
    }
}
