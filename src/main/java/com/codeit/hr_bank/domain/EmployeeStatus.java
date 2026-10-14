package com.codeit.hr_bank.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
/**
 * 직원 재직 상태
 * - 요청/저장 값: ACTIVE, ON_LEAVE, RESIGNED (Swagger Allowed values)
 * - label: 화면 표시용 한글
 */
@Getter
@RequiredArgsConstructor
public enum EmployeeStatus {
    ACTIVE("재직중"),
    ON_LEAVE("휴직중"),
    RESIGNED("퇴사");

    private final String label;
}
