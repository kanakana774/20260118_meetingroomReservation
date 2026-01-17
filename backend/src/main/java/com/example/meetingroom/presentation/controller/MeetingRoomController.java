package com.example.meetingroom.presentation.controller;

import com.example.meetingroom.application.dto.MeetingRoomRequest;
import com.example.meetingroom.application.dto.MeetingRoomResponse;
import com.example.meetingroom.application.usecase.CreateMeetingRoomUseCase;
import com.example.meetingroom.application.usecase.GetMeetingRoomListUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 会議室管理のRESTコントローラー
 * <p>
 * 会議室の作成、一覧取得などのエンドポイントを提供。
 * ビジネスロジックはユースケースに委譲し、コントローラーは薄く保つ。
 */
@RestController
@RequestMapping("/api/meeting-rooms")
public class MeetingRoomController {

    private final CreateMeetingRoomUseCase createUseCase;
    private final GetMeetingRoomListUseCase getListUseCase;

    public MeetingRoomController(
            CreateMeetingRoomUseCase createUseCase,
            GetMeetingRoomListUseCase getListUseCase) {
        this.createUseCase = createUseCase;
        this.getListUseCase = getListUseCase;
    }

    /**
     * 会議室を作成する
     *
     * @param request 会議室作成リクエスト
     * @return 作成された会議室の情報（201 Created）
     */
    @PostMapping
    public ResponseEntity<MeetingRoomResponse> createMeetingRoom(
            @Valid @RequestBody MeetingRoomRequest request) {
        MeetingRoomResponse response = createUseCase.execute(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * 会議室の一覧を取得する
     *
     * @return すべての会議室のリスト（200 OK）
     */
    @GetMapping
    public ResponseEntity<List<MeetingRoomResponse>> getMeetingRooms() {
        List<MeetingRoomResponse> rooms = getListUseCase.execute();
        return ResponseEntity.ok(rooms);
    }
}
