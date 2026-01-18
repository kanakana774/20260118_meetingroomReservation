package com.example.meetingroom.presentation.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * MeetingRoomController の統合テスト
 * <p>
 * 実際のSpring コンテキストを起動し、MockMvc でHTTPリクエストをシミュレート。
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional  // 各テスト後にロールバック
class MeetingRoomControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void 会議室を作成できること() throws Exception {
        String requestBody = """
                {
                    "id": "R001",
                    "name": "大会議室A",
                    "capacity": 20,
                    "location": "3F",
                    "equipment": ["PROJECTOR", "WHITEBOARD"],
                    "status": "AVAILABLE"
                }
                """;

        mockMvc.perform(post("/api/meeting-rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("R001"))
                .andExpect(jsonPath("$.name").value("大会議室A"))
                .andExpect(jsonPath("$.capacity").value(20))
                .andExpect(jsonPath("$.location").value("3F"))
                .andExpect(jsonPath("$.equipment", hasSize(2)))
                .andExpect(jsonPath("$.status").value("AVAILABLE"))
                .andExpect(jsonPath("$.canBeReserved").value(true));
    }

    @Test
    void 会議室一覧を取得できること() throws Exception {
        // 事前にテストデータを作成
        String requestBody1 = """
                {
                    "id": "R100",
                    "name": "会議室1",
                    "capacity": 10,
                    "location": "1F",
                    "equipment": ["PROJECTOR"],
                    "status": "AVAILABLE"
                }
                """;
        mockMvc.perform(post("/api/meeting-rooms")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody1));

        String requestBody2 = """
                {
                    "id": "R200",
                    "name": "会議室2",
                    "capacity": 5,
                    "location": "2F",
                    "equipment": [],
                    "status": "AVAILABLE"
                }
                """;
        mockMvc.perform(post("/api/meeting-rooms")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody2));

        // 一覧取得
        mockMvc.perform(get("/api/meeting-rooms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value("R100"))
                .andExpect(jsonPath("$[1].id").value("R200"));
    }

    @Test
    void 収容人数が0の場合400エラーが返ること() throws Exception {
        String requestBody = """
                {
                    "id": "R002",
                    "name": "会議室B",
                    "capacity": 0,
                    "location": "1F",
                    "equipment": [],
                    "status": "AVAILABLE"
                }
                """;

        mockMvc.perform(post("/api/meeting-rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.details.capacity").exists());
    }

    @Test
    void 収容人数が301の場合400エラーが返ること() throws Exception {
        String requestBody = """
                {
                    "id": "R003",
                    "name": "会議室C",
                    "capacity": 301,
                    "location": "1F",
                    "equipment": [],
                    "status": "AVAILABLE"
                }
                """;

        mockMvc.perform(post("/api/meeting-rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.details.capacity").exists());
    }

    @Test
    void 名前が空の場合400エラーが返ること() throws Exception {
        String requestBody = """
                {
                    "id": "R004",
                    "name": "",
                    "capacity": 10,
                    "location": "1F",
                    "equipment": [],
                    "status": "AVAILABLE"
                }
                """;

        mockMvc.perform(post("/api/meeting-rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.details.name").exists());
    }

    @Test
    void 名前が51文字の場合400エラーが返ること() throws Exception {
        String longName = "a".repeat(51);
        String requestBody = String.format("""
                {
                    "id": "R005",
                    "name": "%s",
                    "capacity": 10,
                    "location": "1F",
                    "equipment": [],
                    "status": "AVAILABLE"
                }
                """, longName);

        mockMvc.perform(post("/api/meeting-rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.details.name").exists());
    }

    @Test
    void 不正なステータス値の場合400エラーが返ること() throws Exception {
        String requestBody = """
                {
                    "id": "R006",
                    "name": "会議室F",
                    "capacity": 10,
                    "location": "1F",
                    "equipment": [],
                    "status": "INVALID_STATUS"
                }
                """;

        mockMvc.perform(post("/api/meeting-rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }

    @Test
    void 不正な設備値の場合400エラーが返ること() throws Exception {
        String requestBody = """
                {
                    "id": "R007",
                    "name": "会議室G",
                    "capacity": 10,
                    "location": "1F",
                    "equipment": ["INVALID_EQUIPMENT"],
                    "status": "AVAILABLE"
                }
                """;

        mockMvc.perform(post("/api/meeting-rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }

    @Test
    void IDなしで会議室を作成できること() throws Exception {
        String requestBody = """
                {
                    "name": "大会議室A",
                    "capacity": 20,
                    "location": "3F",
                    "equipment": ["PROJECTOR", "WHITEBOARD"],
                    "status": "AVAILABLE"
                }
                """;

        mockMvc.perform(post("/api/meeting-rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("大会議室A"))
                .andExpect(jsonPath("$.capacity").value(20))
                .andExpect(jsonPath("$.location").value("3F"))
                .andExpect(jsonPath("$.equipment", hasSize(2)))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));
    }

    @Test
    void IDがnullで会議室を作成できること() throws Exception {
        String requestBody = """
                {
                    "id": null,
                    "name": "会議室X",
                    "capacity": 10,
                    "location": "1F",
                    "equipment": [],
                    "status": "AVAILABLE"
                }
                """;

        mockMvc.perform(post("/api/meeting-rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("会議室X"));
    }
}
