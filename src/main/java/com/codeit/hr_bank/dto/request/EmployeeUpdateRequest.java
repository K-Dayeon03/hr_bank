package com.codeit.hr_bank.dto.request;

import com.codeit.hr_bank.domain.EmployeeStatus;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record EmployeeUpdateRequest(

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

        @NotNull(message = "직원 재직 상태는 필수입니다.")
        EmployeeStatus status,// ACTIVE / ON_LEAVE / RESIGNED 외 값은 자동 거부

        String memo
) {
}