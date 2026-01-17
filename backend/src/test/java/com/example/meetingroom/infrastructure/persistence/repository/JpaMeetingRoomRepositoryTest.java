package com.example.meetingroom.infrastructure.persistence.repository;

import com.example.meetingroom.domain.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * JpaMeetingRoomRepositoryの結合テスト
 * <p>
 * @DataJpaTestを使用して実際のH2データベースでテストを実行。
 * Flywayマイグレーションも自動実行される。
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(com.example.meetingroom.infrastructure.persistence.mapper.MeetingRoomMapper.class)
class JpaMeetingRoomRepositoryTest {

    @Autowired
    private SpringDataMeetingRoomRepository springDataRepository;

    @Autowired
    private com.example.meetingroom.infrastructure.persistence.mapper.MeetingRoomMapper mapper;

    private JpaMeetingRoomRepository repository;

    @BeforeEach
    void setUp() {
        repository = new JpaMeetingRoomRepository(springDataRepository, mapper);
        // テストごとにデータベースをクリーンアップ
        springDataRepository.deleteAll();
    }

    @Test
    @DisplayName("会議室を保存し、IDで取得できる")
    void shouldSaveAndFindMeetingRoom() {
        // Given: ドメインモデルを作成
        MeetingRoom room = new MeetingRoom(
                new MeetingRoomId("room-1"),
                new MeetingRoomName("会議室A"),
                new Capacity(10),
                new Location("1F"),
                Set.of(Equipment.PROJECTOR, Equipment.WHITEBOARD),
                ReservationStatus.AVAILABLE
        );

        // When: 保存
        MeetingRoom savedRoom = repository.save(room);

        // Then: IDで取得して検証
        Optional<MeetingRoom> foundRoom = repository.findById(savedRoom.getId());

        assertThat(foundRoom).isPresent();
        assertThat(foundRoom.get().getId().value()).isEqualTo("room-1");
        assertThat(foundRoom.get().getName().value()).isEqualTo("会議室A");
        assertThat(foundRoom.get().getCapacity().value()).isEqualTo(10);
        assertThat(foundRoom.get().getLocation().value()).isEqualTo("1F");
        assertThat(foundRoom.get().getStatus()).isEqualTo(ReservationStatus.AVAILABLE);
        assertThat(foundRoom.get().getEquipment()).containsExactlyInAnyOrder(
                Equipment.PROJECTOR, Equipment.WHITEBOARD
        );
    }

    @Test
    @DisplayName("存在しないIDで検索すると空のOptionalが返る")
    void shouldReturnEmptyWhenNotFound() {
        // When: 存在しないIDで検索
        Optional<MeetingRoom> result = repository.findById(new MeetingRoomId("non-existent"));

        // Then: 空のOptionalが返る
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("すべての会議室を取得できる")
    void shouldFindAllMeetingRooms() {
        // Given: 複数の会議室を保存
        MeetingRoom room1 = new MeetingRoom(
                new MeetingRoomId("room-1"),
                new MeetingRoomName("会議室A"),
                new Capacity(10),
                new Location("1F"),
                Set.of(Equipment.PROJECTOR),
                ReservationStatus.AVAILABLE
        );

        MeetingRoom room2 = new MeetingRoom(
                new MeetingRoomId("room-2"),
                new MeetingRoomName("会議室B"),
                new Capacity(20),
                new Location("2F"),
                Set.of(Equipment.VIDEO_CONFERENCE),
                ReservationStatus.UNDER_MAINTENANCE
        );

        repository.save(room1);
        repository.save(room2);

        // When: すべての会議室を取得
        List<MeetingRoom> rooms = repository.findAll();

        // Then: 2件取得できる
        assertThat(rooms).hasSize(2);
        assertThat(rooms).extracting(room -> room.getName().value())
                .containsExactlyInAnyOrder("会議室A", "会議室B");
    }

    @Test
    @DisplayName("会議室を削除できる")
    void shouldDeleteMeetingRoom() {
        // Given: 会議室を保存
        MeetingRoom room = new MeetingRoom(
                new MeetingRoomId("room-1"),
                new MeetingRoomName("会議室A"),
                new Capacity(10),
                new Location("1F"),
                Set.of(),
                ReservationStatus.AVAILABLE
        );
        repository.save(room);

        // When: 削除
        repository.delete(room.getId());

        // Then: 存在しなくなる
        Optional<MeetingRoom> result = repository.findById(room.getId());
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("会議室の存在確認ができる")
    void shouldCheckExistence() {
        // Given: 会議室を保存
        MeetingRoom room = new MeetingRoom(
                new MeetingRoomId("room-1"),
                new MeetingRoomName("会議室A"),
                new Capacity(10),
                new Location("1F"),
                Set.of(),
                ReservationStatus.AVAILABLE
        );
        repository.save(room);

        // When & Then: 存在確認
        assertThat(repository.existsById(room.getId())).isTrue();
        assertThat(repository.existsById(new MeetingRoomId("non-existent"))).isFalse();
    }

    @Test
    @DisplayName("設備なしの会議室を保存・取得できる")
    void shouldSaveAndFindMeetingRoomWithoutEquipment() {
        // Given: 設備なしの会議室
        MeetingRoom room = new MeetingRoom(
                new MeetingRoomId("room-1"),
                new MeetingRoomName("シンプル会議室"),
                new Capacity(5),
                new Location("3F"),
                Set.of(),
                ReservationStatus.AVAILABLE
        );

        // When: 保存
        repository.save(room);

        // Then: 設備が空で取得できる
        Optional<MeetingRoom> foundRoom = repository.findById(room.getId());
        assertThat(foundRoom).isPresent();
        assertThat(foundRoom.get().getEquipment()).isEmpty();
    }

    @Test
    @DisplayName("会議室を更新できる")
    void shouldUpdateMeetingRoom() {
        // Given: 会議室を保存
        MeetingRoom room = new MeetingRoom(
                new MeetingRoomId("room-1"),
                new MeetingRoomName("会議室A"),
                new Capacity(10),
                new Location("1F"),
                Set.of(Equipment.PROJECTOR),
                ReservationStatus.AVAILABLE
        );
        repository.save(room);

        // When: ドメインモデルを変更して再保存
        room.updateDetails(
                new MeetingRoomName("会議室A（更新済）"),
                new Capacity(15),
                new Location("2F")
        );
        room.changeStatus(ReservationStatus.UNDER_MAINTENANCE);
        repository.save(room);

        // Then: 更新内容が反映される
        Optional<MeetingRoom> updatedRoom = repository.findById(room.getId());
        assertThat(updatedRoom).isPresent();
        assertThat(updatedRoom.get().getName().value()).isEqualTo("会議室A（更新済）");
        assertThat(updatedRoom.get().getCapacity().value()).isEqualTo(15);
        assertThat(updatedRoom.get().getLocation().value()).isEqualTo("2F");
        assertThat(updatedRoom.get().getStatus()).isEqualTo(ReservationStatus.UNDER_MAINTENANCE);
    }

    @Test
    @DisplayName("複数の設備を持つ会議室を正しく保存・取得できる")
    void shouldSaveAndFindMeetingRoomWithMultipleEquipment() {
        // Given: すべての設備を持つ会議室
        MeetingRoom room = new MeetingRoom(
                new MeetingRoomId("room-1"),
                new MeetingRoomName("フル装備会議室"),
                new Capacity(30),
                new Location("10F"),
                Set.of(
                        Equipment.PROJECTOR,
                        Equipment.WHITEBOARD,
                        Equipment.VIDEO_CONFERENCE,
                        Equipment.MONITOR,
                        Equipment.SPEAKERS
                ),
                ReservationStatus.AVAILABLE
        );

        // When: 保存
        repository.save(room);

        // Then: すべての設備が取得できる
        Optional<MeetingRoom> foundRoom = repository.findById(room.getId());
        assertThat(foundRoom).isPresent();
        assertThat(foundRoom.get().getEquipment()).hasSize(5);
        assertThat(foundRoom.get().getEquipment()).containsExactlyInAnyOrder(
                Equipment.PROJECTOR,
                Equipment.WHITEBOARD,
                Equipment.VIDEO_CONFERENCE,
                Equipment.MONITOR,
                Equipment.SPEAKERS
        );
    }
}
