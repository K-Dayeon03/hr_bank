package com.codeit.hr_bank.dto.request;

import java.time.LocalDate;
//부서 수정 요청
public record DepartmentUpdateRequest(
        String name, //부서 이름
        String description, //부서 설명
        LocalDate establishedDate //부서 설립일
) {
}
