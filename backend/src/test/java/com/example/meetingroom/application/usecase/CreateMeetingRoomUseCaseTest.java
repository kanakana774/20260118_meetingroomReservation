package com.example.meetingroom.application.usecase;

import com.example.meetingroom.application.dto.MeetingRoomRequest;
import com.example.meetingroom.application.dto.MeetingRoomResponse;
import com.example.meetingroom.domain.model.MeetingRoomId;
import com.example.meetingroom.testutil.InMemoryMeetingRoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CreateMeetingRoomUseCaseTest {

    private InMemoryMeetingRoomRepository repository;
    private CreateMeetingRoomUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = new InMemoryMeetingRoomRepository();
        useCase = new CreateMeetingRoomUseCase(repository);
    }

    @Test
    void 正常に会議室を作成できる() {
        // Given
        MeetingRoomRequest request = new MeetingRoomRequest(
                "ROOM-001",
                "会議室A",
                10,
                "3階",
                Set.of("PROJECTOR", "WHITEBOARD"),
                "AVAILABLE"
        );

        // When
        MeetingRoomResponse response = useCase.execute(request);

        // Then
        assertThat(response.id()).isEqualTo("ROOM-001");
        assertThat(response.name()).isEqualTo("会議室A");
        assertThat(response.capacity()).isEqualTo(10);
        assertThat(response.location()).isEqualTo("3階");
        assertThat(response.equipment()).containsExactlyInAnyOrder("PROJECTOR", "WHITEBOARD");
        assertThat(response.status()).isEqualTo("AVAILABLE");
        assertThat(response.canBeReserved()).isTrue();

        // リポジトリにも保存されていることを確認
        MeetingRoomId id = new MeetingRoomId("ROOM-001");
        assertThat(repository.findById(id)).isPresent();
    }

    @Test
    void 無効な会議室名の場合はIllegalArgumentExceptionがスローされる() {
        // Given
        MeetingRoomRequest request = new MeetingRoomRequest(
                "ROOM-001",
                "",  // 空文字
                10,
                "3階",
                Set.of(),
                "AVAILABLE"
        );

        // When & Then
        assertThatThrownBy(() -> useCase.execute(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("会議室名は必須です");
    }

    @Test
    void 収容人数が範囲外の場合はIllegalArgumentExceptionがスローされる() {
        // Given
        MeetingRoomRequest request = new MeetingRoomRequest(
                "ROOM-001",
                "会議室A",
                500,  // 上限超過
                "3階",
                Set.of(),
                "AVAILABLE"
        );

        // When & Then
        assertThatThrownBy(() -> useCase.execute(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("収容人数");
    }

    @Test
    void 設備がnullの場合は空のSetとして扱われる() {
        // Given
        MeetingRoomRequest request = new MeetingRoomRequest(
                "ROOM-001",
                "会議室A",
                10,
                "3階",
                null,  // null
                "AVAILABLE"
        );

        // When
        MeetingRoomResponse response = useCase.execute(request);

        // Then
        assertThat(response.equipment()).isEmpty();
    }

    @Test
    void UNDER_MAINTENANCE状態の会議室は予約不可() {
        // Given
        MeetingRoomRequest request = new MeetingRoomRequest(
                "ROOM-001",
                "会議室A",
                10,
                "3階",
                Set.of(),
                "UNDER_MAINTENANCE"
        );

        // When
        MeetingRoomResponse response = useCase.execute(request);

        // Then
        assertThat(response.status()).isEqualTo("UNDER_MAINTENANCE");
        assertThat(response.canBeReserved()).isFalse();
    }

    @Test
    void IDがnullの場合はUUIDが自動生成される() {
        // Given
        MeetingRoomRequest request = new MeetingRoomRequest(
                null,  // ID not provided
                "会議室A",
                10,
                "3階",
                Set.of("PROJECTOR"),
                "AVAILABLE"
        );

        // When
        MeetingRoomResponse response = useCase.execute(request);

        // Then
        assertThat(response.id()).isNotNull();
        assertThat(response.id()).matches(
                "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}"
        );
        assertThat(response.name()).isEqualTo("会議室A");
        assertThat(response.capacity()).isEqualTo(10);
    }

    @Test
    void IDが空文字の場合はUUIDが自動生成される() {
        // Given
        MeetingRoomRequest request = new MeetingRoomRequest(
                "",  // Blank ID
                "会議室B",
                10,
                "3階",
                Set.of(),
                "AVAILABLE"
        );

        // When
        MeetingRoomResponse response = useCase.execute(request);

        // Then
        assertThat(response.id()).isNotBlank();
        assertThat(response.id()).matches(
                "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}"
        );
        assertThat(response.name()).isEqualTo("会議室B");
    }

    @Test
    void IDが指定された場合はそのIDが使用される() {
        // Given
        MeetingRoomRequest request = new MeetingRoomRequest(
                "CUSTOM-ID-001",  // Explicit ID
                "会議室C",
                10,
                "3階",
                Set.of(),
                "AVAILABLE"
        );

        // When
        MeetingRoomResponse response = useCase.execute(request);

        // Then
        assertThat(response.id()).isEqualTo("CUSTOM-ID-001");
        assertThat(response.name()).isEqualTo("会議室C");
    }
}
