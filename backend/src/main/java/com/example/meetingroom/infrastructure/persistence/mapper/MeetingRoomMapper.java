package com.example.meetingroom.infrastructure.persistence.mapper;

import com.example.meetingroom.domain.model.*;
import com.example.meetingroom.infrastructure.persistence.entity.MeetingRoomJpaEntity;
import org.springframework.stereotype.Component;

import java.util.HashSet;

/**
 * ドメインモデル（MeetingRoom）とJPAエンティティ（MeetingRoomJpaEntity）の変換を行うMapper
 * <p>
 * Infrastructure層に配置し、Value Objectsとプリミティブ型の相互変換を担当する。
 */
@Component
public class MeetingRoomMapper {

    /**
     * ドメインモデル → JPAエンティティ
     *
     * @param domain ドメインモデル
     * @return JPAエンティティ
     */
    public MeetingRoomJpaEntity toJpaEntity(MeetingRoom domain) {
        if (domain == null) {
            return null;
        }

        return MeetingRoomJpaEntity.builder()
                .id(domain.getId().value())
                .name(domain.getName().value())
                .capacity(domain.getCapacity().value())
                .location(domain.getLocation().value())
                .status(domain.getStatus().name())
                .equipment(new HashSet<>(domain.getEquipment()))
                .build();
    }

    /**
     * JPAエンティティ → ドメインモデル
     *
     * @param entity JPAエンティティ
     * @return ドメインモデル
     */
    public MeetingRoom toDomainModel(MeetingRoomJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return new MeetingRoom(
                new MeetingRoomId(entity.getId()),
                new MeetingRoomName(entity.getName()),
                new Capacity(entity.getCapacity()),
                new Location(entity.getLocation()),
                entity.getEquipment(),
                ReservationStatus.valueOf(entity.getStatus())
        );
    }
}
