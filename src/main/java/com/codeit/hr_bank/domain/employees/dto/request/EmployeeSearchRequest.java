package com.codeit.hr_bank.domain.employees.dto.request;

import com.codeit.hr_bank.domain.employees.entity.EmployeeStatus;
import com.codeit.hr_bank.global.dto.request.CursorPageRequest;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record EmployeeSearchRequest (
        String nameOrEmail, //직원 이름 또는 이메일

        String employeeNumber, //사원번호

        String departmentName, //부서 이름

        String position, //직함

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hireDateFrom, //입사일 시작

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hireDateTo, //입사일 종료

        EmployeeStatus status, //상태 (재직중, 휴직중, 퇴사)

        Long idAfter,

        String cursor,

        @Min(1) @Max(100)
        Integer size,

        String sortField,

        String sortDirection
) implements CursorPageRequest {
    public EmployeeSearchRequest{
        if (size == null) size = 10;
        if (sortField == null) sortField = "name";
        if (sortDirection == null) sortDirection = "asc";
    }
}
