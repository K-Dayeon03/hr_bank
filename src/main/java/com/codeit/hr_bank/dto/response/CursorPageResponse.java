package com.codeit.hr_bank.dto.response;

import java.util.List;
//커서기반페이지응답
public record CursorPageResponse<T>(
        List<T> content,
        String nextCursor,
        Long nextIdAfter,
        int size,
        Long totalElements,
        boolean hasNext
) {
}
