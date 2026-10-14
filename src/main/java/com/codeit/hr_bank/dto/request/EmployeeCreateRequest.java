package com.codeit.hr_bank.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record EmployeeCreateRequest(
    //직원 등록 요청

    @NotBlank(message = "직원의 이름은 필수입니다.")
    String name,

    @NotBlank(message = "이메일은 필수입니다.")
    @Size(max = 50)
    @Email
    String email,


    @NotNull(message = "직원의 부서 번호는 필수입니다.")
    Long departmentId,

    @NotBlank(message = "직원의 직함을 필수입니다.")
    String position,

    @NotNull(message = "직원 입사일 필수입니다.")
    LocalDate hireDate,

    String memo             // 선택 입력 (null 허용)


) {}
