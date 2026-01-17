package com.example.meetingroom.domain.repository;

import com.example.meetingroom.domain.model.MeetingRoom;
import com.example.meetingroom.domain.model.MeetingRoomId;

import java.util.List;
import java.util.Optional;

/**
 * 会議室リポジトリのインターフェース
 * <p>
 * Domain層に配置し、Infrastructure層で実装する。
 * Spring Data JPAに依存しない純粋なインターフェース。
 */
public interface MeetingRoomRepository {

    /**
     * 会議室を保存
     *
     * @param meetingRoom 保存する会議室
     * @return 保存された会議室
     */
    MeetingRoom save(MeetingRoom meetingRoom);

    /**
     * IDで会議室を検索
     *
     * @param id 会議室ID
     * @return 見つかった場合はOptional.of(meetingRoom)、見つからない場合はOptional.empty()
     */
    Optional<MeetingRoom> findById(MeetingRoomId id);

    /**
     * すべての会議室を取得
     *
     * @return 会議室のリスト（空の場合は空リスト）
     */
    List<MeetingRoom> findAll();

    /**
     * 会議室を削除
     *
     * @param id 削除する会議室のID
     */
    void delete(MeetingRoomId id);

    /**
     * IDの会議室が存在するかチェック
     *
     * @param id 会議室ID
     * @return 存在する場合true
     */
    boolean existsById(MeetingRoomId id);
}
