package com.codeit.hr_bank.domain.employees.repository;

import com.codeit.hr_bank.domain.employees.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long>,
        JpaSpecificationExecutor<Employee>
{
    //이메일은 다른 직원과 중복되면 안된다.
    //직원 등록할 때 쓰임
    boolean existsByEmail(String email);
    //이메일이 이거고,id가 내 id가 아닌 직원이 있는지?
    //나 말고 다른 사람을 찾음
    //직원 수정할 때 쓰임
    boolean existsByEmailAndIdNot(String email, Long id);
    // 부서 삭제용: 소속된 직원이 없는 경우에만 부서를 삭제할 수 있다.
    //부서 삭제할 때 쓰임
    boolean existsByDepartment_Id(Long departmentId);
    // 부서에 소속된 직원 수: 부서 응답(employeeCount)에 쓰임
    Long countByDepartment_Id(Long departmentId);

    // 사번으로 직원 찾기: 이력 상세 조회(employeeName, profileImageId)에 쓰임
    Optional<Employee> findByEmployeeNumber(String employeeNumber);
}
