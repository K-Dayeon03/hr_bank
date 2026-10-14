package com.codeit.hr_bank.exception;

import org.springframework.http.HttpStatus;
public enum ErrorCode {
    // ── 사용자(User) 도메인 — U로 시작 ─────────────────────────────────
    EMAIL_ALREADY_EXISTS("E001", HttpStatus.CONFLICT, "이미 사용중인 이메일입니다."),
    EMPLOYEE_NUMBER_ALREADY_EXISTS("E002", HttpStatus.CONFLICT, "이미 사용중인 사원번호입니다."),
    EMPLOYEE_NOT_FOUND("E003", HttpStatus.NOT_FOUND, "직원을 찾을 수 없습니다.");
    private final String code;             // "A001" — HTTP 상태와 독립적인 안정 식별자
    private final HttpStatus status;       // 이 에러의 HTTP 상태
    private final String defaultMessage;

    ErrorCode(String code, HttpStatus status, String defaultMessage) {
        this.code = code;
        this.status = status;
        this.defaultMessage = defaultMessage;
    }

    public String getCode() { return code; }
    public HttpStatus getStatus() { return status; }
    public String getDefaultMessage() { return defaultMessage; }

}
