package com.codeit.hr_bank.global.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

/**
 * 전역 예외 처리기 (고객 상담 창구)
 * - 모든 컨트롤러에서 터진 예외를 여기서 받아, 알맞은 상태 코드와 메시지로 바꿔서 응답한다.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ① 서비스에서 던진 IllegalArgumentException → 400 Bad Request
    //    예: "이미 존재하는 부서 이름입니다.", "존재하지 않는 부서입니다."
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException e) {
        ErrorResponse body = new ErrorResponse(
                400,                 // 잘못된 요청
                e.getMessage(),      // 서비스에서 throw할 때 적은 메시지
                LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // ② @Valid 검사 실패(@NotBlank, @NotNull 위반) → 400 Bad Request
    //    어떤 칸이 왜 틀렸는지 첫 번째 오류를 메시지로 보여 준다
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().get(0).getField()   // 틀린 칸 이름 (예: name)
                + ": "
                + e.getBindingResult().getFieldErrors().get(0).getDefaultMessage(); // 이유 (예: 공백일 수 없습니다)
        ErrorResponse body = new ErrorResponse(400, message, LocalDateTime.now());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }
}