package com.example.meetingroom.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MeetingRoomNameTest {

    @Test
    void 正常な会議室名で生成できる() {
        // Given & When
        MeetingRoomName name = new MeetingRoomName("会議室A");

        // Then
        assertThat(name.value()).isEqualTo("会議室A");
    }

    @Test
    void 前後の空白は自動的にトリムされる() {
        // Given & When
        MeetingRoomName name = new MeetingRoomName("  会議室B  ");

        // Then
        assertThat(name.value()).isEqualTo("会議室B");
    }

    @Test
    void 最大50文字の会議室名で生成できる() {
        // Given
        String fiftyChars = "a".repeat(50);

        // When
        MeetingRoomName name = new MeetingRoomName(fiftyChars);

        // Then
        assertThat(name.value()).hasSize(50);
    }

    @Test
    void nullの場合は例外をスローする() {
        // Given & When & Then
        assertThatThrownBy(() -> new MeetingRoomName(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("会議室名は必須です");
    }

    @Test
    void 空文字の場合は例外をスローする() {
        // Given & When & Then
        assertThatThrownBy(() -> new MeetingRoomName(""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("会議室名は必須です");
    }

    @Test
    void 空白のみの場合は例外をスローする() {
        // Given & When & Then
        assertThatThrownBy(() -> new MeetingRoomName("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("会議室名は必須です");
    }

    @Test
    void 文字数が51以上の場合は例外をスローする() {
        // Given
        String fiftyOneChars = "a".repeat(51);

        // When & Then
        assertThatThrownBy(() -> new MeetingRoomName(fiftyOneChars))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("会議室名は50文字以内である必要があります");
    }

    @Test
    void 同じ値のMeetingRoomNameは等しい() {
        // Given
        MeetingRoomName name1 = new MeetingRoomName("会議室A");
        MeetingRoomName name2 = new MeetingRoomName("会議室A");

        // When & Then
        assertThat(name1).isEqualTo(name2);
        assertThat(name1.hashCode()).isEqualTo(name2.hashCode());
    }

    @Test
    void 異なる値のMeetingRoomNameは等しくない() {
        // Given
        MeetingRoomName name1 = new MeetingRoomName("会議室A");
        MeetingRoomName name2 = new MeetingRoomName("会議室B");

        // When & Then
        assertThat(name1).isNotEqualTo(name2);
    }
}
