package com.example.meetingroom.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CapacityTest {

    @Test
    void 正常な収容人数で生成できる() {
        // Given & When
        Capacity capacity = new Capacity(10);

        // Then
        assertThat(capacity.value()).isEqualTo(10);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 50, 150, 300})
    void 境界値を含む正常な値で生成できる(int value) {
        // Given & When
        Capacity capacity = new Capacity(value);

        // Then
        assertThat(capacity.value()).isEqualTo(value);
    }

    @Test
    void 収容人数が0の場合は例外をスローする() {
        // Given & When & Then
        assertThatThrownBy(() -> new Capacity(0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("収容人数は1人以上300人以内である必要があります");
    }

    @Test
    void 収容人数が負の値の場合は例外をスローする() {
        // Given & When & Then
        assertThatThrownBy(() -> new Capacity(-1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("収容人数は1人以上300人以内である必要があります");
    }

    @Test
    void 収容人数が301人以上の場合は例外をスローする() {
        // Given & When & Then
        assertThatThrownBy(() -> new Capacity(301))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("収容人数は1人以上300人以内である必要があります");
    }

    @Test
    void 同じ値のCapacityは等しい() {
        // Given
        Capacity capacity1 = new Capacity(10);
        Capacity capacity2 = new Capacity(10);

        // When & Then
        assertThat(capacity1).isEqualTo(capacity2);
        assertThat(capacity1.hashCode()).isEqualTo(capacity2.hashCode());
    }

    @Test
    void 異なる値のCapacityは等しくない() {
        // Given
        Capacity capacity1 = new Capacity(10);
        Capacity capacity2 = new Capacity(20);

        // When & Then
        assertThat(capacity1).isNotEqualTo(capacity2);
    }
}
