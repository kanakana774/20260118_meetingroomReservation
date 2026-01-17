package com.example.meetingroom.infrastructure.persistence.repository;

import com.example.meetingroom.infrastructure.persistence.entity.MeetingRoomJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA用の会議室リポジトリインターフェース
 * <p>
 * JpaRepositoryを継承することで、基本的なCRUD操作が自動的に提供される。
 * このインターフェースはInfrastructure層内部でのみ使用される。
 */
interface SpringDataMeetingRoomRepository extends JpaRepository<MeetingRoomJpaEntity, String> {
    // JpaRepositoryが提供する基本メソッド:
    // - save(S entity)
    // - findById(ID id)
    // - findAll()
    // - deleteById(ID id)
    // - existsById(ID id)
    //
    // 必要に応じてカスタムクエリメソッドをここに追加可能
}
