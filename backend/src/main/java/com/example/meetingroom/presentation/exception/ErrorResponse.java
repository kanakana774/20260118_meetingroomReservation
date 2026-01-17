package com.example.meetingroom.presentation.exception;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * APIエラーレスポンスの標準形式
 * <p>
 * すべての例外をこの形式に変換してクライアントに返却する。
 */
public record ErrorResponse(
        String message,               // ユーザー向けエラーメッセージ
        String code,                  // エラーコード（例: "ROOM_NOT_FOUND"）
        LocalDateTime timestamp,      // エラー発生時刻
        Map<String, String> details   // フィールドごとのエラー詳細（オプション）
) {
    /**
     * シンプルなエラーレスポンスを生成（詳細なし）
     */
    public static ErrorResponse of(String message, String code) {
        return new ErrorResponse(message, code, LocalDateTime.now(), null);
    }

    /**
     * 詳細付きエラーレスポンスを生成
     */
    public static ErrorResponse of(String message, String code, Map<String, String> details) {
        return new ErrorResponse(message, code, LocalDateTime.now(), details);
    }
}
