-- 会議室テーブルの作成
CREATE TABLE meeting_rooms (
    id VARCHAR(255) PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    capacity INTEGER NOT NULL,
    location VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL,
    CONSTRAINT chk_capacity CHECK (capacity >= 1 AND capacity <= 300)
);

-- 会議室設備テーブルの作成（@ElementCollection用）
CREATE TABLE meeting_room_equipment (
    meeting_room_id VARCHAR(255) NOT NULL,
    equipment VARCHAR(50) NOT NULL,
    CONSTRAINT fk_meeting_room_equipment
        FOREIGN KEY (meeting_room_id)
        REFERENCES meeting_rooms(id)
        ON DELETE CASCADE
);

-- 設備テーブルのインデックス作成（検索パフォーマンス向上）
CREATE INDEX idx_meeting_room_equipment ON meeting_room_equipment(meeting_room_id);
