package com.codeit.hr_bank.domain.employees.dto.response;

import java.time.LocalDate;

//직원 수 추이 정보
public record EmployeeTrendDto(
    LocalDate date,
    Long count,
    Long change,
    Double changeRate
) {}
