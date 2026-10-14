package com.codeit.hr_bank.dto.request;

import com.codeit.hr_bank.domain.EmployeeStatus;

import java.time.LocalDate;

/**
 * 직원 목록 검색 조건 (query parameter)
 * - 모든 필드 선택값: null이면 해당 조건으로 필터링하지 않음
 * - 페이지네이션/정렬 값은 CursorPageRequest에서 따로 받음
 */
public record EmployeeSearchCondition(
        String nameOrEmail,       // 이름 또는 이메일 (부분 일치)
        String employeeNumber,    // 사원번호
        String departmentName,    // 부서 이름
        String position,          // 직함
        LocalDate hireDateFrom,   // 입사일 시작
        LocalDate hireDateTo,     // 입사일 종료
        EmployeeStatus status     // ACTIVE / ON_LEAVE / RESIGNED
) {}