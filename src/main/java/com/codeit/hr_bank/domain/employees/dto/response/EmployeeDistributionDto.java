package com.codeit.hr_bank.domain.employees.dto.response;
//직원 분포 정보
public record EmployeeDistributionDto (
    String groupKey,
    Long count,
    Double percentage
) {
}
