package com.example.meetingroom.application.usecase;

import com.example.meetingroom.application.dto.MeetingRoomResponse;
import com.example.meetingroom.domain.model.Capacity;
import com.example.meetingroom.domain.model.Equipment;
import com.example.meetingroom.domain.model.Location;
import com.example.meetingroom.domain.model.MeetingRoom;
import com.example.meetingroom.domain.model.MeetingRoomId;
import com.example.meetingroom.domain.model.MeetingRoomName;
import com.example.meetingroom.domain.model.ReservationStatus;
import com.example.meetingroom.testutil.InMemoryMeetingRoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class GetMeetingRoomListUseCaseTest {

    private InMemoryMeetingRoomRepository repository;
    private GetMeetingRoomListUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = new InMemoryMeetingRoomRepository();
        useCase = new GetMeetingRoomListUseCase(repository);
    }

    @Test
    void 複数の会議室を取得できる() {
        // Given
        MeetingRoom room1 = createMeetingRoom("ROOM-001", "会議室A");
        MeetingRoom room2 = createMeetingRoom("ROOM-002", "会議室B");
        repository.save(room1);
        repository.save(room2);

        // When
        List<MeetingRoomResponse> responses = useCase.execute();

        // Then
        assertThat(responses).hasSize(2);
        assertThat(responses)
                .extracting(MeetingRoomResponse::id)
                .containsExactlyInAnyOrder("ROOM-001", "ROOM-002");
    }

    @Test
    void 会議室が存在しない場合は空のリストを返す() {
        // Given (何もデータがない)

        // When
        List<MeetingRoomResponse> responses = useCase.execute();

        // Then
        assertThat(responses).isEmpty();
    }

    @Test
    void DTOに正しく変換されている() {
        // Given
        MeetingRoom room = new MeetingRoom(
                new MeetingRoomId("ROOM-001"),
                new MeetingRoomName("会議室A"),
                new Capacity(10),
                new Location("3階"),
                Set.of(Equipment.PROJECTOR),
                ReservationStatus.AVAILABLE
        );
        repository.save(room);

        // When
        List<MeetingRoomResponse> responses = useCase.execute();

        // Then
        assertThat(responses).hasSize(1);
        MeetingRoomResponse response = responses.get(0);
        assertThat(response.id()).isEqualTo("ROOM-001");
        assertThat(response.name()).isEqualTo("会議室A");
        assertThat(response.capacity()).isEqualTo(10);
        assertThat(response.location()).isEqualTo("3階");
        assertThat(response.equipment()).containsExactly("PROJECTOR");
        assertThat(response.status()).isEqualTo("AVAILABLE");
        assertThat(response.canBeReserved()).isTrue();
    }

    @Test
    void 異なる状態の会議室を正しく変換できる() {
        // Given
        MeetingRoom availableRoom = createMeetingRoom("ROOM-001", "会議室A");
        MeetingRoom maintenanceRoom = new MeetingRoom(
                new MeetingRoomId("ROOM-002"),
                new MeetingRoomName("会議室B"),
                new Capacity(20),
                new Location("4階"),
                Set.of(),
                ReservationStatus.UNDER_MAINTENANCE
        );
        repository.save(availableRoom);
        repository.save(maintenanceRoom);

        // When
        List<MeetingRoomResponse> responses = useCase.execute();

        // Then
        assertThat(responses).hasSize(2);

        MeetingRoomResponse room1 = responses.stream()
                .filter(r -> r.id().equals("ROOM-001"))
                .findFirst()
                .orElseThrow();
        assertThat(room1.canBeReserved()).isTrue();

        MeetingRoomResponse room2 = responses.stream()
                .filter(r -> r.id().equals("ROOM-002"))
                .findFirst()
                .orElseThrow();
        assertThat(room2.canBeReserved()).isFalse();
    }

    // ヘルパーメソッド
    private MeetingRoom createMeetingRoom(String id, String name) {
        return new MeetingRoom(
                new MeetingRoomId(id),
                new MeetingRoomName(name),
                new Capacity(10),
                new Location("3階"),
                Set.of(),
                ReservationStatus.AVAILABLE
        );
    }
}
