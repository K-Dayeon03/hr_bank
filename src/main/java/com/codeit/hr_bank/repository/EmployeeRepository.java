package com.codeit.hr_bank.repository;

import com.codeit.hr_bank.domain.Employee;
import org.springframework.data.jpa.repository.JpaRepository;


public interface EmployeeRepository extends JpaRepository<Employee, Long> {

}
