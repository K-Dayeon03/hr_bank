package com.codeit.hr_bank.domain.employees.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EmployeeStatus {
    //프론트에 재직중을 보여줘야하는 부분이라, 한글도 같이 보이도록하기
    ACTIVE("재직중"), //재직중
    ON_LEAVE("휴직중"), //휴직중
    RESIGNED("퇴사"); //퇴사

    private final String description; //한글 설명

}
