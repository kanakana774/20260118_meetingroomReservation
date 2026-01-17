package com.example.meetingroom.domain.model;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MeetingRoomTest {

    @Test
    void 正しいパラメータで会議室を生成できる() {
        // Given
        MeetingRoomId id = new MeetingRoomId("ROOM-001");
        MeetingRoomName name = new MeetingRoomName("会議室A");
        Capacity capacity = new Capacity(10);
        Location location = new Location("3階");
        Set<Equipment> equipment = Set.of(Equipment.PROJECTOR, Equipment.WHITEBOARD);
        ReservationStatus status = ReservationStatus.AVAILABLE;

        // When
        MeetingRoom room = new MeetingRoom(id, name, capacity, location, equipment, status);

        // Then
        assertThat(room.getId()).isEqualTo(id);
        assertThat(room.getName()).isEqualTo(name);
        assertThat(room.getCapacity()).isEqualTo(capacity);
        assertThat(room.getLocation()).isEqualTo(location);
        assertThat(room.getEquipment()).containsExactlyInAnyOrder(Equipment.PROJECTOR, Equipment.WHITEBOARD);
        assertThat(room.getStatus()).isEqualTo(status);
    }

    @Test
    void 設備がnullの場合は空のSetとして扱われる() {
        // Given
        MeetingRoomId id = new MeetingRoomId("ROOM-001");
        MeetingRoomName name = new MeetingRoomName("会議室A");
        Capacity capacity = new Capacity(10);
        Location location = new Location("3階");
        ReservationStatus status = ReservationStatus.AVAILABLE;

        // When
        MeetingRoom room = new MeetingRoom(id, name, capacity, location, null, status);

        // Then
        assertThat(room.getEquipment()).isEmpty();
    }

    @Test
    void AVAILABLE状態の会議室は予約可能() {
        // Given
        MeetingRoom room = createMeetingRoom(ReservationStatus.AVAILABLE);

        // When & Then
        assertThat(room.canBeReserved()).isTrue();
    }

    @Test
    void UNDER_MAINTENANCE状態の会議室は予約不可() {
        // Given
        MeetingRoom room = createMeetingRoom(ReservationStatus.UNDER_MAINTENANCE);

        // When & Then
        assertThat(room.canBeReserved()).isFalse();
    }

    @Test
    void CLOSED状態の会議室は予約不可() {
        // Given
        MeetingRoom room = createMeetingRoom(ReservationStatus.CLOSED);

        // When & Then
        assertThat(room.canBeReserved()).isFalse();
    }

    @Test
    void 会議室情報を更新できる() {
        // Given
        MeetingRoom room = createMeetingRoom(ReservationStatus.AVAILABLE);
        MeetingRoomName newName = new MeetingRoomName("会議室B");
        Capacity newCapacity = new Capacity(20);
        Location newLocation = new Location("4階");

        // When
        room.updateDetails(newName, newCapacity, newLocation);

        // Then
        assertThat(room.getName()).isEqualTo(newName);
        assertThat(room.getCapacity()).isEqualTo(newCapacity);
        assertThat(room.getLocation()).isEqualTo(newLocation);
    }

    @Test
    void 予約状態を変更できる() {
        // Given
        MeetingRoom room = createMeetingRoom(ReservationStatus.AVAILABLE);

        // When
        room.changeStatus(ReservationStatus.UNDER_MAINTENANCE);

        // Then
        assertThat(room.getStatus()).isEqualTo(ReservationStatus.UNDER_MAINTENANCE);
        assertThat(room.canBeReserved()).isFalse();
    }

    @Test
    void 設備を持っているかチェックできる() {
        // Given
        MeetingRoom room = createMeetingRoomWithEquipment(Set.of(Equipment.PROJECTOR));

        // When & Then
        assertThat(room.hasEquipment(Equipment.PROJECTOR)).isTrue();
        assertThat(room.hasEquipment(Equipment.WHITEBOARD)).isFalse();
    }

    @Test
    void 設備を追加できる() {
        // Given
        MeetingRoom room = createMeetingRoomWithEquipment(Set.of(Equipment.PROJECTOR));

        // When
        boolean added = room.addEquipment(Equipment.WHITEBOARD);

        // Then
        assertThat(added).isTrue();
        assertThat(room.hasEquipment(Equipment.WHITEBOARD)).isTrue();
        assertThat(room.getEquipment()).hasSize(2);
    }

    @Test
    void 既に存在する設備を追加しようとした場合falseを返す() {
        // Given
        MeetingRoom room = createMeetingRoomWithEquipment(Set.of(Equipment.PROJECTOR));

        // When
        boolean added = room.addEquipment(Equipment.PROJECTOR);

        // Then
        assertThat(added).isFalse();
        assertThat(room.getEquipment()).hasSize(1);
    }

    @Test
    void 設備を削除できる() {
        // Given
        MeetingRoom room = createMeetingRoomWithEquipment(Set.of(Equipment.PROJECTOR, Equipment.WHITEBOARD));

        // When
        boolean removed = room.removeEquipment(Equipment.PROJECTOR);

        // Then
        assertThat(removed).isTrue();
        assertThat(room.hasEquipment(Equipment.PROJECTOR)).isFalse();
        assertThat(room.getEquipment()).hasSize(1);
    }

    @Test
    void 存在しない設備を削除しようとした場合falseを返す() {
        // Given
        MeetingRoom room = createMeetingRoomWithEquipment(Set.of(Equipment.PROJECTOR));

        // When
        boolean removed = room.removeEquipment(Equipment.WHITEBOARD);

        // Then
        assertThat(removed).isFalse();
        assertThat(room.getEquipment()).hasSize(1);
    }

    @Test
    void getEquipmentで取得したSetは不変() {
        // Given
        MeetingRoom room = createMeetingRoomWithEquipment(Set.of(Equipment.PROJECTOR));

        // When
        Set<Equipment> equipment = room.getEquipment();

        // Then
        assertThatThrownBy(() -> equipment.add(Equipment.WHITEBOARD))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void 同じIDの会議室は等しい() {
        // Given
        MeetingRoomId id = new MeetingRoomId("ROOM-001");
        MeetingRoom room1 = new MeetingRoom(
                id,
                new MeetingRoomName("会議室A"),
                new Capacity(10),
                new Location("3階"),
                Set.of(),
                ReservationStatus.AVAILABLE
        );
        MeetingRoom room2 = new MeetingRoom(
                id,
                new MeetingRoomName("会議室B"),
                new Capacity(20),
                new Location("4階"),
                Set.of(),
                ReservationStatus.CLOSED
        );

        // When & Then
        assertThat(room1).isEqualTo(room2);
        assertThat(room1.hashCode()).isEqualTo(room2.hashCode());
    }

    @Test
    void 異なるIDの会議室は等しくない() {
        // Given
        MeetingRoom room1 = createMeetingRoom(ReservationStatus.AVAILABLE);
        MeetingRoom room2 = new MeetingRoom(
                new MeetingRoomId("ROOM-002"),
                new MeetingRoomName("会議室A"),
                new Capacity(10),
                new Location("3階"),
                Set.of(),
                ReservationStatus.AVAILABLE
        );

        // When & Then
        assertThat(room1).isNotEqualTo(room2);
    }

    @Test
    void nullを渡すとNullPointerExceptionをスローする() {
        // Given
        MeetingRoomId id = new MeetingRoomId("ROOM-001");
        MeetingRoomName name = new MeetingRoomName("会議室A");
        Capacity capacity = new Capacity(10);
        Location location = new Location("3階");
        ReservationStatus status = ReservationStatus.AVAILABLE;

        // When & Then
        assertThatThrownBy(() -> new MeetingRoom(null, name, capacity, location, Set.of(), status))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new MeetingRoom(id, null, capacity, location, Set.of(), status))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new MeetingRoom(id, name, null, location, Set.of(), status))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new MeetingRoom(id, name, capacity, null, Set.of(), status))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new MeetingRoom(id, name, capacity, location, Set.of(), null))
                .isInstanceOf(NullPointerException.class);
    }

    // ヘルパーメソッド

    private MeetingRoom createMeetingRoom(ReservationStatus status) {
        return new MeetingRoom(
                new MeetingRoomId("ROOM-001"),
                new MeetingRoomName("会議室A"),
                new Capacity(10),
                new Location("3階"),
                Set.of(),
                status
        );
    }

    private MeetingRoom createMeetingRoomWithEquipment(Set<Equipment> equipment) {
        return new MeetingRoom(
                new MeetingRoomId("ROOM-001"),
                new MeetingRoomName("会議室A"),
                new Capacity(10),
                new Location("3階"),
                equipment,
                ReservationStatus.AVAILABLE
        );
    }
}
