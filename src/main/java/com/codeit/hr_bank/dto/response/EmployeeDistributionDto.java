package com.codeit.hr_bank.dto.response;

/**
 * 직원 분포 정보 응답 DTO
 * - 부서별 또는 직함별 직원 수와 비율
 */
public record EmployeeDistributionDto(
        String groupKey,     // 분류명 (부서명 또는 직함)
        Long count,          // 직원 수
        Double percentage    // 비율(%), 예: 33.3
) {}