package com.codeit.hr_bank.domain.departments.dto.request;

import java.time.LocalDate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DepartmentCreateRequest(
        @NotBlank String name,             // 빈칸·공백만 있는 값 금지
        @NotBlank String description,
        @NotNull LocalDate establishedDate // 날짜는 null만 아니면 OK
) {}