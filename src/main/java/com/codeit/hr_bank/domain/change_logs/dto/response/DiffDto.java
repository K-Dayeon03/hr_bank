package com.codeit.hr_bank.domain.change_logs.dto.response;

import com.codeit.hr_bank.domain.change_logs.entity.ChangeLogDiff;

public record DiffDto(
        //직원 정보 수정 이력 변경 내용(상세 조회용)
        String propertyName, //속성 이름 (직함)
        String before, //수정 전 값
        String after //수정 후 값
) {
    public static DiffDto from(ChangeLogDiff diff) {
        return new DiffDto(diff.getPropertyName(), diff.getBefore(), diff.getAfter());
    }
}
