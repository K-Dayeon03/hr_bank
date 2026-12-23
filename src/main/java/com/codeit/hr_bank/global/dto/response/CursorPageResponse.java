package com.codeit.hr_bank.global.dto.response;

import java.util.List;

public record CursorPageResponse<T>(
        //커서 기반 페이지 응답
        List<T> content, // 실제 데이터 목록
        String nextCursor, //다음 페이지 요청에 사용할 cursor
        Long nextIdAfter, //다음 페이지 요청에 사용할 idAfter
        int size,// 이번 응답 데이터 개수
        long totalElements,  //현재 필터 조건에 맞는 전체 데이터 개수
        boolean hasNext //다음 페이지 존재 여부
) {
}
