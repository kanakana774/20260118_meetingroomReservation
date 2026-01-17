package com.example.meetingroom.application.usecase;

import com.example.meetingroom.application.dto.MeetingRoomRequest;
import com.example.meetingroom.application.dto.MeetingRoomResponse;
import com.example.meetingroom.domain.model.Capacity;
import com.example.meetingroom.domain.model.Equipment;
import com.example.meetingroom.domain.model.Location;
import com.example.meetingroom.domain.model.MeetingRoom;
import com.example.meetingroom.domain.model.MeetingRoomId;
import com.example.meetingroom.domain.model.MeetingRoomName;
import com.example.meetingroom.domain.model.ReservationStatus;
import com.example.meetingroom.domain.repository.MeetingRoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * 会議室作成のユースケース
 */
@Service
@Transactional
public class CreateMeetingRoomUseCase {

    private final MeetingRoomRepository repository;

    public CreateMeetingRoomUseCase(MeetingRoomRepository repository) {
        this.repository = repository;
    }

    /**
     * 会議室を作成
     *
     * @param request 会議室作成リクエスト
     * @return 作成された会議室のレスポンス
     */
    public MeetingRoomResponse execute(MeetingRoomRequest request) {
        // 1. DTOをドメインモデルに変換
        MeetingRoom meetingRoom = convertToMeetingRoom(request);

        // 2. 永続化
        MeetingRoom savedRoom = repository.save(meetingRoom);

        // 3. レスポンスDTOに変換して返却
        return MeetingRoomResponse.from(savedRoom);
    }

    /**
     * リクエストDTOをドメインモデルに変換
     */
    private MeetingRoom convertToMeetingRoom(MeetingRoomRequest request) {
        MeetingRoomId id = new MeetingRoomId(request.id());
        MeetingRoomName name = new MeetingRoomName(request.name());
        Capacity capacity = new Capacity(request.capacity());
        Location location = new Location(request.location());

        Set<Equipment> equipment = request.equipment().stream()
                .map(Equipment::valueOf)
                .collect(Collectors.toSet());

        ReservationStatus status = ReservationStatus.valueOf(request.status());

        return new MeetingRoom(id, name, capacity, location, equipment, status);
    }
}
