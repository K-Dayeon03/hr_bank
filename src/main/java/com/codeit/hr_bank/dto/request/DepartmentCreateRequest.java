package com.codeit.hr_bank.dto.request;

import java.time.LocalDate;

public record DepartmentCreateRequest(
        //부서 등록 요청
        String name, //부서 이름
        String description, //부서 설명
        LocalDate establishedDate //부서 설립일
) {
}
