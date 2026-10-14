package com.codeit.hr_bank.dto.response;

import java.time.Instant;

/**
 * 에러 응답 DTO
 * - 모든 API의 실패 응답(400, 404, 500 등)에 공통 사용
 * - Swagger Schema "ErrorResponse"와 필드 4개 일치
 */
public record ErrorResponse(
        Instant timestamp,   // 에러 발생 시간 (UTC, 예: 2025-03-06T05:39:06.152068Z)
        int status,          // HTTP 상태 코드 (예: 400)
        String message,      // 에러 메시지 (예: "잘못된 요청입니다.")
        String details       // 에러 상세 내용 (예: "부서 코드는 필수입니다.")
) {
    /**
     * 에러 응답 생성 편의 메서드
     * - timestamp는 생성 시점으로 자동 세팅
     */
    public static ErrorResponse of(int status, String message, String details) {
        return new ErrorResponse(Instant.now(), status, message, details);
    }
}