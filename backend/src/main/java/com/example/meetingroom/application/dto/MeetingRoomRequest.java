package com.example.meetingroom.application.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

/**
 * 会議室作成のリクエストDTO
 * <p>
 * プレゼンテーション層からアプリケーション層へのデータ転送用。
 * 値オブジェクトではなくプリミティブ型と標準型を使用。
 */
public record MeetingRoomRequest(
        // Optional - backend generates UUID if null/blank
        String id,

        @NotBlank(message = "名前は必須です")
        @Size(max = 50, message = "名前は50文字以内である必要があります")
        String name,

        @NotNull(message = "収容人数は必須です")
        @Min(value = 1, message = "収容人数は1人以上である必要があります")
        @Max(value = 300, message = "収容人数は300人以内である必要があります")
        Integer capacity,

        @NotBlank(message = "場所は必須です")
        String location,

        Set<String> equipment,  // Enum名をString化 (e.g., "PROJECTOR")

        @NotBlank(message = "ステータスは必須です")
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
