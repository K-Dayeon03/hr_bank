package com.codeit.hr_bank.global.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 전역 예외 처리기 (고객 상담 창구)
 * - 모든 컨트롤러에서 터진 예외를 여기서 받아, 알맞은 상태 코드와 ErrorResponse 모양으로 바꿔서 응답한다.
 * - message: 큰 분류("잘못된 요청입니다."), details: 구체적인 이유
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String BAD_REQUEST_MESSAGE = "잘못된 요청입니다.";

    // ① 서비스에서 던진 IllegalArgumentException → 400 Bad Request
    //    details 예: "이미 존재하는 부서 이름입니다.", "이미 존재하는 이메일입니다." (중복, 잘못된 값)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException e) {
        ErrorResponse body = ErrorResponse.of(400, BAD_REQUEST_MESSAGE, e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // ② 찾는 게 없을 때(NotFoundException) → 404 Not Found
    //    details 예: "존재하지 않는 직원입니다. ID =1", "존재하지 않는 부서입니다. ID =999"
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(NotFoundException e) {
        ErrorResponse body = ErrorResponse.of(404, "리소스를 찾을 수 없습니다.", e.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }


    // ③ @Valid 검사 실패(@NotBlank, @NotNull, @Email 위반) → 400 Bad Request
    //    details 예: "name: 공백일 수 없습니다" (틀린 칸 이름 + 이유, 첫 번째 오류만)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e) {
        String details = e.getBindingResult().getFieldErrors().get(0).getField()    // 틀린 칸 이름 (예: name)
                + ": "
                + e.getBindingResult().getFieldErrors().get(0).getDefaultMessage(); // 이유 (예: 공백일 수 없습니다)
        ErrorResponse body = ErrorResponse.of(400, BAD_REQUEST_MESSAGE, details);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // ④ JSON을 읽다가 실패 (괄호가 깨졌거나, enum에 없는 값 "WORKING" 등) → 400 Bad Request
    //    이 핸들러가 없으면 Spring 기본 에러 모양으로 나가서 우리 ErrorResponse와 모양이 달라진다
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleNotReadable(HttpMessageNotReadableException e) {
        ErrorResponse body = ErrorResponse.of(400, BAD_REQUEST_MESSAGE, "요청 본문(JSON)의 형식이나 값이 올바르지 않습니다.");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }
}
