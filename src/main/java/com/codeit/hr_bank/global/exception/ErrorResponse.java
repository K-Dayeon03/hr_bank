package com.codeit.hr_bank.global.exception;

import java.time.Instant;

/**
 * 에러가 났을 때 손님에게 돌려줄 응답 모양 (Swagger의 ErrorResponse와 같은 순서)
 * - timestamp: Instant는 세계 표준시(UTC) 기준이라 JSON에 "...Z"로 나간다 (Swagger 예시와 동일)
 */
public record ErrorResponse(
        Instant timestamp, //언제 났는지 (예: "2025-03-06T05:39:06.152068Z")
        int status,        //상태코드 (예: 400)
        String message,    //큰 분류 (예: "잘못된 요청입니다.")
        String details     //구체적인 이유 (예: "이미 존재하는 부서 이름입니다.")
) {
    // 공통 도우미: 시간은 지금, 나머지 3개만 받아서 만든다 (핸들러마다 Instant.now()를 반복하지 않게)
    public static ErrorResponse of(int status, String message, String details) {
        return new ErrorResponse(Instant.now(), status, message, details);
    }
}
