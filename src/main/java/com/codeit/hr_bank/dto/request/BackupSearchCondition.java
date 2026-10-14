package com.codeit.hr_bank.dto.request;

import com.codeit.hr_bank.domain.BackupStatus;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.Instant;

/**
 * 데이터 백업 목록 검색 조건 (query parameter)
 * - 모든 필드 선택값: null이면 해당 조건으로 필터링하지 않음
 * - 페이지네이션/정렬은 CursorPageRequest에서 받음
 */
public record BackupSearchCondition(
        String worker,                 // 작업자 (요청자 IP 등)
        BackupStatus status,           // IN_PROGRESS / COMPLETED / FAILED

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        Instant startedAtFrom,         // 시작 시간 범위 시작

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        Instant startedAtTo            // 시작 시간 범위 종료
) {}