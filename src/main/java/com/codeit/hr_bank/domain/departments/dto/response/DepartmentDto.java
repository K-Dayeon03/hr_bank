package com.codeit.hr_bank.domain.departments.dto.response;

import com.codeit.hr_bank.domain.departments.entity.Department;

import java.time.LocalDate;

public record DepartmentDto(
        Long id,
        String name,
        String description,
        LocalDate establishedDate,
        Long employeeCount
) {
    // 엔티티 → 응답 DTO로 변환
    // employeeCount는 엔티티에 없으니까 밖에서 세어서 넘겨받음
    public static DepartmentDto from(Department department, Long employeeCount) {
        return new DepartmentDto(
                department.getId(),
                department.getName(),
                department.getDescription(),
                department.getEstablishedDate(),
                employeeCount
        );
    }
}