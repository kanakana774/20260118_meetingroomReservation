package com.example.meetingroom.infrastructure.persistence.entity;

import com.example.meetingroom.domain.model.Equipment;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

/**
 * 会議室のJPAエンティティ
 * <p>
 * ドメインモデル（MeetingRoom）とは分離し、データベーステーブルとのマッピングに特化。
 * Value Objectsはプリミティブ型にフラット化して保持する。
 */
@Entity
@Table(name = "meeting_rooms")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MeetingRoomJpaEntity {

    /**
     * 会議室ID（主キー）
     */
    @Id
    @Column(name = "id", nullable = false, length = 255)
    private String id;

    /**
     * 会議室名
     */
    @Column(name = "name", nullable = false, length = 50)
    private String name;

    /**
     * 収容人数
     */
    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    /**
     * 場所・フロア情報
     */
    @Column(name = "location", nullable = false)
    private String location;

    /**
     * 予約可能状態
     * <p>
     * EnumをString型で保存（ReservationStatus.name()）
     */
    @Column(name = "status", nullable = false, length = 50)
    private String status;

    /**
     * 設備一覧
     * <p>
     * @ElementCollectionで別テーブル（meeting_room_equipment）に保存
     * Enumerated(STRING)でEnum名を文字列として保存
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "meeting_room_equipment",
        joinColumns = @JoinColumn(name = "meeting_room_id")
    )
    @Column(name = "equipment")
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Set<Equipment> equipment = new HashSet<>();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MeetingRoomJpaEntity)) return false;
        MeetingRoomJpaEntity that = (MeetingRoomJpaEntity) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "MeetingRoomJpaEntity{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", capacity=" + capacity +
                ", location='" + location + '\'' +
                ", status='" + status + '\'' +
                ", equipment=" + equipment +
                '}';
    }
}
