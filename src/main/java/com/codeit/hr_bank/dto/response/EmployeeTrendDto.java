package com.codeit.hr_bank.dto.response;

import java.time.LocalDate;

//직원 수 추이정보
public record EmployeeTrendDto(
        LocalDate date,//시점(날짜)
        Long count,//직원 수
        Long change,//증감
        Double changeRate //증감률
) {
}
