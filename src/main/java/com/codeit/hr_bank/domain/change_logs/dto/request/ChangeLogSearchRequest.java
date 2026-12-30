package com.codeit.hr_bank.domain.change_logs.dto.request;

import com.codeit.hr_bank.domain.change_logs.entity.ChangeLogType;
import com.codeit.hr_bank.global.dto.request.CursorPageRequest;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

public record ChangeLogSearchRequest(

        String employeeNumber, //대상 직원 사번

        ChangeLogType type, //이력 유형(CREATED, UPDATED, DELETED)

        String memo,

        String ipAddress,

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime atFrom, //수정 일시(부터)

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime atTo, //수정 일시(까지)

        Long idAfter, //이전 페이지 마지막 요소 id

        String cursor, //커서(다음 페이지 시작점)

        @Min(1) @Max(100)
        Integer size, //페이지 크기(기본값: 10)

        String sortField, //정렬 필드

        String sortDirection //정렬 방향
) implements CursorPageRequest {
    public ChangeLogSearchRequest{
        if (size == null) size = 10;
        if (sortField == null) sortField = "at";  // 이력 기본값
        if (sortDirection == null) sortDirection = "desc";
    }

}
