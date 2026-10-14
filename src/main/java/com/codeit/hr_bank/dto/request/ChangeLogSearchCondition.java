package com.codeit.hr_bank.dto.request;

import com.codeit.hr_bank.domain.ChangeLogType;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.Instant;

/**
 * 직원 정보 수정 이력 검색 조건 (query parameter)
 * - 모든 필드 선택값: null이면 해당 조건으로 필터링하지 않음
 * - 페이지네이션/정렬은 CursorPageRequest에서 받음
 */
public record ChangeLogSearchCondition(
        String employeeNumber,   // 대상 직원 사번
        ChangeLogType type,      // CREATED / UPDATED / DELETED
        String memo,             // 내용 (부분 일치)
        String ipAddress,        // 요청자 IP 주소

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        Instant atFrom,          // 수정 일시 시작 (예: 2025-03-06T05:39:06Z)

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        Instant atTo             // 수정 일시 종료
) {}