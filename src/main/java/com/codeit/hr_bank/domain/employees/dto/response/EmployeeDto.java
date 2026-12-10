package com.codeit.hr_bank.domain.employees.dto.response;

import com.codeit.hr_bank.domain.employees.entity.Employee;

import java.time.LocalDate;

//직원 정보
//응답 DTO에는 검증 어노테이션이 필요없다.
public record EmployeeDto(
        Long id,

        String name,

        String email,

        String employeeNumber,

        Long departmentId,

        String departmentName,

        String position,

        LocalDate hireDate,

        String status,

        Long profileImageId


) {
    public static EmployeeDto from(Employee employee) {
        return new EmployeeDto(
                employee.getId(),
                employee.getName(),
                employee.getEmail(),
                employee.getEmployeeNumber(),
                employee.getDepartment().getId(),
                employee.getDepartment().getName(),
                employee.getPosition(),
                employee.getHireDate(),
                employee.getStatus().name(), //"ACTIVE"프론트와 약속한 값
                employee.getProfileImageId());
    }
}
