package com.codeit.hr_bank.domain.employees.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

//직원 등록 요청
public record EmployeeCreateRequest(
        //직원이름
        @NotBlank
        String name,

        @Email
        @NotBlank
        String email,

        @NotNull
        Long departmentId,

        @NotBlank
        String position,

        @NotNull
        LocalDate hireDate,
        //선택값
        String memo
) {
}
