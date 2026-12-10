package com.codeit.hr_bank.domain.employees.service;

import com.codeit.hr_bank.domain.departments.entity.Department;
import com.codeit.hr_bank.domain.departments.repository.DepartmentRepository;
import com.codeit.hr_bank.domain.employees.dto.request.EmployeeCreateRequest;
import com.codeit.hr_bank.domain.employees.dto.request.EmployeeUpdateRequest;
import com.codeit.hr_bank.domain.employees.dto.response.EmployeeDto;
import com.codeit.hr_bank.domain.employees.entity.Employee;
import com.codeit.hr_bank.domain.employees.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    @Transactional
    public EmployeeDto create(EmployeeCreateRequest request) {
        if (employeeRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("이미 존재하는 이메일입니다.");
        }

        //2. 부서 아이디로 부서 객체 찾기 -> 없으면 예외
        Department department = getDepartmentOrThrow(request.departmentId());
        //사원번호 만들기 (자동 부여)
        String employeeNumber = generateEmployeeNumber(request.hireDate());

        //직원 객체 만들기(프로필 이미지는 아직 없어서 null)
        Employee employee = new Employee(request.name(), request.email(), employeeNumber, department,request.position(),request.hireDate(), null);

        //저장
        Employee saved = employeeRepository.save(employee);

        //응답 DTO로 바꿔서 돌려주기
        return EmployeeDto.from(saved);

    }

    @Transactional
    public EmployeeDto update(Long id, EmployeeUpdateRequest request){
        Employee emp = getEmployeeOrThrow(id);
        if(employeeRepository.existsByEmailAndIdNot(request.email(), id)){
            throw new IllegalArgumentException("이미 존재하는 이메일입니다.");
        }
        //2. 부서 아이디로 부서 객체 찾기 -> 없으면 예외
        Department department = getDepartmentOrThrow(request.departmentId());
        //값 바꾸기
        emp.update(request.name(), request.email(),department, request.position(), request.hireDate(),request.status());

        return EmployeeDto.from(emp);
    }

    @Transactional
    public void delete(Long id){
        Employee emp = getEmployeeOrThrow(id);
        employeeRepository.delete(emp);
    // TODO: 파일 기능 생기면 프로필 이미지도 함께 삭제
    }

    //조회
    @Transactional(readOnly = true)
    public EmployeeDto findById(Long id){
        Employee emp = getEmployeeOrThrow(id);
        return EmployeeDto.from(emp);
    }

    private Employee getEmployeeOrThrow(Long id){
        return employeeRepository.findById(id).orElseThrow(()-> new IllegalArgumentException("존재하지 않는 직원입니다. ID =" + id));
    }

    //자동 부여 메서드
    private String generateEmployeeNumber(LocalDate hireDate){
        return "EMP-" + hireDate.getYear()+"-"+ System.currentTimeMillis();
    }

    // 부서 id로 부서를 찾아서 돌려주고, 없으면 예외
    private Department getDepartmentOrThrow(Long departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 부서입니다. ID =" + departmentId));
    }
}
