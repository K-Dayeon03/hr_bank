package com.codeit.hr_bank.dto.request;

/**
 * 부서 목록 검색 조건 (query parameter)
 * - 모든 필드 선택값: null이면 해당 조건으로 필터링하지 않음
 * - 페이지네이션/정렬 값은 CursorPageRequest에서 따로 받음
 */
public record DepartmentSearchCondition(
        String nameOrDescription      // 부서이름 또는 이메일 (부분 일치)

) {}