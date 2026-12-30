package com.codeit.hr_bank.domain.departments.dto.request;

import com.codeit.hr_bank.global.dto.request.CursorPageRequest;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record DepartmentSearchRequest(
        String nameOrDescription, // 부서만의 검색 조건
        Long idAfter, //이전 페이지 마지막 요소 id
        String cursor, //커서(다음 페이지 시작점)
        @Min(1) @Max(100)
        Integer size, //페이지 크기(기본값: 10)
        String sortField, //정렬 필드
        String sortDirection //정렬 방향
) implements CursorPageRequest {
    public DepartmentSearchRequest {
        if (size == null) size = 10;
        if (sortField == null) sortField = "establishedDate";  // 부서 기본값
        if (sortDirection == null) sortDirection = "asc";
    }
}