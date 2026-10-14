package com.codeit.hr_bank.dto.response;

import java.time.LocalDate;

//부서 정보
public record DepartmentDto(
        Long id, //부서 ID
        String name, //부서 이름
        String description, //부서 설명
        LocalDate establishedDate, //부서 설립일
        Long employeeCount //소속 직원 수
) {
}
