package com.example.meetingroom.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MeetingRoomIdTest {

    @Test
    void 正常な会議室IDで生成できる() {
        // Given & When
        MeetingRoomId id = new MeetingRoomId("ROOM-001");

        // Then
        assertThat(id.value()).isEqualTo("ROOM-001");
    }

    @Test
    void UUID形式のIDで生成できる() {
        // Given
        String uuid = "550e8400-e29b-41d4-a716-446655440000";

        // When
        MeetingRoomId id = new MeetingRoomId(uuid);

        // Then
        assertThat(id.value()).isEqualTo(uuid);
    }

    @Test
    void nullの場合は例外をスローする() {
        // Given & When & Then
        assertThatThrownBy(() -> new MeetingRoomId(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("会議室IDは必須です");
    }

    @Test
    void 空文字の場合は例外をスローする() {
        // Given & When & Then
        assertThatThrownBy(() -> new MeetingRoomId(""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("会議室IDは必須です");
    }

    @Test
    void 空白のみの場合は例外をスローする() {
        // Given & When & Then
        assertThatThrownBy(() -> new MeetingRoomId("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("会議室IDは必須です");
    }

    @Test
    void 同じ値のMeetingRoomIdは等しい() {
        // Given
        MeetingRoomId id1 = new MeetingRoomId("ROOM-001");
        MeetingRoomId id2 = new MeetingRoomId("ROOM-001");

        // When & Then
        assertThat(id1).isEqualTo(id2);
        assertThat(id1.hashCode()).isEqualTo(id2.hashCode());
    }

    @Test
    void 異なる値のMeetingRoomIdは等しくない() {
        // Given
        MeetingRoomId id1 = new MeetingRoomId("ROOM-001");
        MeetingRoomId id2 = new MeetingRoomId("ROOM-002");

        // When & Then
        assertThat(id1).isNotEqualTo(id2);
    }
}
