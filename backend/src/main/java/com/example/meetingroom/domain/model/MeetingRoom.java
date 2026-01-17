package com.example.meetingroom.domain.model;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * 会議室エンティティ（集約ルート）
 */
public class MeetingRoom {

    private final MeetingRoomId id;
    private MeetingRoomName name;
    private Capacity capacity;
    private Location location;
    private Set<Equipment> equipment;
    private ReservationStatus status;

    /**
     * 会議室を新規作成
     */
    public MeetingRoom(
            MeetingRoomId id,
            MeetingRoomName name,
            Capacity capacity,
            Location location,
            Set<Equipment> equipment,
            ReservationStatus status
    ) {
        this.id = Objects.requireNonNull(id, "会議室IDは必須です");
        this.name = Objects.requireNonNull(name, "会議室名は必須です");
        this.capacity = Objects.requireNonNull(capacity, "収容人数は必須です");
        this.location = Objects.requireNonNull(location, "場所は必須です");
        this.equipment = equipment != null ? new HashSet<>(equipment) : new HashSet<>();
        this.status = Objects.requireNonNull(status, "予約状態は必須です");
    }

    /**
     * 会議室が予約可能かどうかを判定
     *
     * @return 予約可能な場合true
     */
    public boolean canBeReserved() {
        return status.canBeReserved();
    }

    /**
     * 会議室情報を更新
     */
    public void updateDetails(MeetingRoomName name, Capacity capacity, Location location) {
        this.name = Objects.requireNonNull(name, "会議室名は必須です");
        this.capacity = Objects.requireNonNull(capacity, "収容人数は必須です");
        this.location = Objects.requireNonNull(location, "場所は必須です");
    }

    /**
     * 予約状態を変更
     */
    public void changeStatus(ReservationStatus status) {
        this.status = Objects.requireNonNull(status, "予約状態は必須です");
    }

    /**
     * 特定の設備を持っているかチェック
     */
    public boolean hasEquipment(Equipment equipment) {
        return this.equipment.contains(equipment);
    }

    /**
     * 設備を追加
     *
     * @return 追加に成功した場合true（既に存在する場合false）
     */
    public boolean addEquipment(Equipment equipment) {
        Objects.requireNonNull(equipment, "設備は必須です");
        return this.equipment.add(equipment);
    }

    /**
     * 設備を削除
     *
     * @return 削除に成功した場合true（存在しない場合false）
     */
    public boolean removeEquipment(Equipment equipment) {
        Objects.requireNonNull(equipment, "設備は必須です");
        return this.equipment.remove(equipment);
    }

    // ゲッター

    public MeetingRoomId getId() {
        return id;
    }

    public MeetingRoomName getName() {
        return name;
    }

    public Capacity getCapacity() {
        return capacity;
    }

    public Location getLocation() {
        return location;
    }

    /**
     * 設備の不変コピーを返す
     */
    public Set<Equipment> getEquipment() {
        return Collections.unmodifiableSet(equipment);
    }

    public ReservationStatus getStatus() {
        return status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MeetingRoom that = (MeetingRoom) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "MeetingRoom{" +
                "id=" + id +
                ", name=" + name +
                ", capacity=" + capacity +
                ", location=" + location +
                ", equipment=" + equipment +
                ", status=" + status +
                '}';
    }
}
