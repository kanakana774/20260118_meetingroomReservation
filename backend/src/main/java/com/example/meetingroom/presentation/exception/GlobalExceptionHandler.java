package com.example.meetingroom.presentation.exception;

import com.example.meetingroom.domain.exception.MeetingRoomNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * グローバル例外ハンドラー
 * <p>
 * ドメイン例外をHTTPレスポンスに変換し、統一的なエラー形式で返却する。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 会議室が見つからない場合（404 Not Found）
     */
    @ExceptionHandler(MeetingRoomNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleMeetingRoomNotFound(MeetingRoomNotFoundException ex) {
        logger.warn("会議室が見つかりません: {}", ex.getMessage());
        ErrorResponse error = ErrorResponse.of(ex.getMessage(), "ROOM_NOT_FOUND");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    /**
     * 不正な引数（400 Bad Request）
     * <p>
     * 値オブジェクトのバリデーション違反や不正な列挙型変換時にスローされる。
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        logger.warn("不正な入力値: {}", ex.getMessage());

        String message = ex.getMessage();
        // enum変換エラーの場合、より分かりやすいメッセージに変換
        if (message != null && message.contains("No enum constant")) {
            message = "指定された値が不正です。有効な値を指定してください。";
        }

        ErrorResponse error = ErrorResponse.of(message, "INVALID_INPUT");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    /**
     * 不正な状態（409 Conflict）
     * <p>
     * ビジネスルール違反（例: 予約済みの会議室を削除しようとした）
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleIllegalState(IllegalStateException ex) {
        logger.warn("不正な状態遷移: {}", ex.getMessage());
        ErrorResponse error = ErrorResponse.of(ex.getMessage(), "INVALID_STATE");
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    /**
     * Bean Validationエラー（400 Bad Request）
     * <p>
     * @Valid アノテーションによる検証失敗時にスローされる。
     * フィールドごとのエラーメッセージを details に含める。
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationError(MethodArgumentNotValidException ex) {
        logger.warn("バリデーションエラー: {}", ex.getMessage());

        Map<String, String> details = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            details.put(error.getField(), error.getDefaultMessage());
        }

        ErrorResponse error = ErrorResponse.of(
                "入力値に誤りがあります",
                "VALIDATION_ERROR",
                details
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    /**
     * 予期しないエラー（500 Internal Server Error）
     * <p>
     * 上記以外のすべての例外をキャッチし、内部エラーとして処理。
     * スタックトレースはログに記録するが、クライアントには詳細を返さない。
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedError(RuntimeException ex) {
        logger.error("予期しないエラーが発生しました", ex);

        ErrorResponse error = ErrorResponse.of(
                "システムエラーが発生しました。しばらくしてから再度お試しください。",
                "INTERNAL_SERVER_ERROR"
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
