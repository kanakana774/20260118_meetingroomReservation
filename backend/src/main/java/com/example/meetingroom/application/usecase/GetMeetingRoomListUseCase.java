package com.example.meetingroom.application.usecase;

import com.example.meetingroom.application.dto.MeetingRoomResponse;
import com.example.meetingroom.domain.model.MeetingRoom;
import com.example.meetingroom.domain.repository.MeetingRoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 会議室一覧取得のユースケース
 */
@Service
@Transactional(readOnly = true)
public class GetMeetingRoomListUseCase {

    private final MeetingRoomRepository repository;

    public GetMeetingRoomListUseCase(MeetingRoomRepository repository) {
        this.repository = repository;
    }

    /**
     * すべての会議室を取得
     *
     * @return 会議室のレスポンスリスト
     */
    public List<MeetingRoomResponse> execute() {
        List<MeetingRoom> rooms = repository.findAll();

        return rooms.stream()
                .map(MeetingRoomResponse::from)
                .toList();
    }
}
