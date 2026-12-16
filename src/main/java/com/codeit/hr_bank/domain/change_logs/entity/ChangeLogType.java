package com.codeit.hr_bank.domain.change_logs.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ChangeLogType {
    CREATED("직원 추가"),
    UPDATED("정보 수정"),
    DELETED("직원 삭제");

    private final String description; //한글 설명

}
