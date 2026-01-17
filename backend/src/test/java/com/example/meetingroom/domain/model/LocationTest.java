package com.example.meetingroom.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LocationTest {

    @Test
    void 正常な場所で生成できる() {
        // Given & When
        Location location = new Location("3階");

        // Then
        assertThat(location.value()).isEqualTo("3階");
    }

    @Test
    void 前後の空白は自動的にトリムされる() {
        // Given & When
        Location location = new Location("  東館2F  ");

        // Then
        assertThat(location.value()).isEqualTo("東館2F");
    }

    @Test
    void nullの場合は例外をスローする() {
        // Given & When & Then
        assertThatThrownBy(() -> new Location(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("場所は必須です");
    }

    @Test
    void 空文字の場合は例外をスローする() {
        // Given & When & Then
        assertThatThrownBy(() -> new Location(""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("場所は必須です");
    }

    @Test
    void 空白のみの場合は例外をスローする() {
        // Given & When & Then
        assertThatThrownBy(() -> new Location("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("場所は必須です");
    }

    @Test
    void 同じ値のLocationは等しい() {
        // Given
        Location location1 = new Location("3階");
        Location location2 = new Location("3階");

        // When & Then
        assertThat(location1).isEqualTo(location2);
        assertThat(location1.hashCode()).isEqualTo(location2.hashCode());
    }

    @Test
    void 異なる値のLocationは等しくない() {
        // Given
        Location location1 = new Location("3階");
        Location location2 = new Location("4階");

        // When & Then
        assertThat(location1).isNotEqualTo(location2);
    }
}
