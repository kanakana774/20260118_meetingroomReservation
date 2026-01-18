package com.example.meetingroom.infrastructure.persistence.repository;

import com.example.meetingroom.domain.model.MeetingRoom;
import com.example.meetingroom.domain.model.MeetingRoomId;
import com.example.meetingroom.domain.repository.MeetingRoomRepository;
import com.example.meetingroom.infrastructure.persistence.entity.MeetingRoomJpaEntity;
import com.example.meetingroom.infrastructure.persistence.mapper.MeetingRoomMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * MeetingRoomRepositoryのJPA実装
 * <p>
 * ドメイン層のインターフェースを実装し、Spring Data JPAを使用してデータベース操作を行う。
 * すべてのメソッドでMapperを使用してDomain ⇔ JPA変換を実施する。
 */
@Repository
@RequiredArgsConstructor
public class JpaMeetingRoomRepository implements MeetingRoomRepository {

    private final SpringDataMeetingRoomRepository jpaRepository;
    private final MeetingRoomMapper mapper;

    @Override
    public MeetingRoom save(MeetingRoom meetingRoom) {
        // 1. Domain → JPA変換
        MeetingRoomJpaEntity entity = Objects.requireNonNull(
                mapper.toJpaEntity(meetingRoom),
                "Entity mapping failed: result is null");

        // 2. JPA保存
        MeetingRoomJpaEntity savedEntity = jpaRepository.save(entity);

        // 3. JPA → Domain変換
        return mapper.toDomainModel(savedEntity);
    }

    @Override
    public Optional<MeetingRoom> findById(MeetingRoomId id) {
        return jpaRepository.findById(id.value())
                .map(mapper::toDomainModel);
    }

    @Override
    public List<MeetingRoom> findAll() {
        return jpaRepository.findAll().stream()
                .map(mapper::toDomainModel)
                .toList();
    }

    @Override
    public void delete(MeetingRoomId id) {
        jpaRepository.deleteById(id.value());
    }

    @Override
    public boolean existsById(MeetingRoomId id) {
        return jpaRepository.existsById(id.value());
    }
}
