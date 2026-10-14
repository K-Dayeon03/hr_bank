package com.codeit.hr_bank.dto.response;

import com.codeit.hr_bank.domain.Employee;
import com.codeit.hr_bank.domain.EmployeeStatus;

import java.time.LocalDate;

/**
 * 직원 정보 응답 DTO
 * - Swagger Schema "EmployeeDto"와 필드 10개 일치
 */
public record EmployeeDto(
        Long id,                // 직원 ID
        String name,            // 직원 이름
        String email,           // 직원 이메일
        String employeeNumber,  // 사원번호
        Long departmentId,      // 부서 ID
        String departmentName,  // 부서 이름
        String position,        // 직함
        LocalDate hireDate,     // 입사일
        EmployeeStatus status,  // 재직 상태
        Long profileImageId     // 프로필 이미지 ID (없으면 null)
) {
        /**
         * 엔터티 → 응답 DTO 변환
         * - 인자 순서는 위 필드 선언 순서와 반드시 같아야 함
         */
        public static EmployeeDto from(Employee employee) {
                return new EmployeeDto(
                        employee.getId(),
                        employee.getName(),
                        employee.getEmail(),
                        employee.getEmployeeNumber(),
                        employee.getDepartment().getId(),    // 연관된 부서 엔터티에서 ID
                        employee.getDepartment().getName(),  // 연관된 부서 엔터티에서 이름
                        employee.getPosition(),
                        employee.getHireDate(),
                        employee.getStatus(),
                        employee.getProfileImageId()
                );
        }
}
