package com.example.meetingroom.testutil;

import com.example.meetingroom.domain.model.MeetingRoom;
import com.example.meetingroom.domain.model.MeetingRoomId;
import com.example.meetingroom.domain.repository.MeetingRoomRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * テスト用のインメモリ会議室リポジトリ
 * <p>
 * JPA実装なしでユースケースのロジックをテストするための実装。
 * HashMapで永続化をシミュレート。
 */
public class InMemoryMeetingRoomRepository implements MeetingRoomRepository {

    private final Map<MeetingRoomId, MeetingRoom> store = new HashMap<>();

    @Override
    public MeetingRoom save(MeetingRoom meetingRoom) {
        store.put(meetingRoom.getId(), meetingRoom);
        return meetingRoom;
    }

    @Override
    public Optional<MeetingRoom> findById(MeetingRoomId id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<MeetingRoom> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void delete(MeetingRoomId id) {
        store.remove(id);
    }

    @Override
    public boolean existsById(MeetingRoomId id) {
        return store.containsKey(id);
    }

    /**
     * テスト用のヘルパーメソッド
     * <p>
     * テスト間のデータ隔離のためにストアをクリアする
     */
    public void clear() {
        store.clear();
    }
}
