package com.codeit.hr_bank.domain.departments.service;

import com.codeit.hr_bank.domain.departments.dto.request.DepartmentCreateRequest;
import com.codeit.hr_bank.domain.departments.dto.request.DepartmentUpdateRequest;
import com.codeit.hr_bank.domain.departments.dto.response.DepartmentDto;
import com.codeit.hr_bank.domain.departments.entity.Department;
import com.codeit.hr_bank.domain.departments.repository.DepartmentRepository;
import com.codeit.hr_bank.domain.employees.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    //등록
    @Transactional
    public DepartmentDto create(DepartmentCreateRequest request) {
        if (departmentRepository.existsByName(request.name())) {
            throw new IllegalArgumentException("이미 존재하는 부서 이름입니다.");
        }
        Department dept = new Department(request.name(), request.description(), request.establishedDate());
        Department saved = departmentRepository.save(dept);
        return DepartmentDto.from(saved, 0L);
    }
    //수정
    @Transactional
    public DepartmentDto update( Long id, DepartmentUpdateRequest request){
        //결과는 optional이라는 상자에 담겨온다. 부서가 있으면 상자 안에 들어 있고, 없으면 빈 상자
        //.orElseThrow(...)상자를 열어서 안에 있으면 꺼내주고, 비어 있으면 예외를 던진다.
        Department dept = getDepartmentOrThrow(id);
        if(departmentRepository.existsByNameAndIdNot(request.name(), id)){
            throw new IllegalArgumentException("이미 존재하는 부서 이름입니다.");
        }
        //값 바꾸기
        dept.update(request.name(), request.description(),request.establishedDate());
        Long employeeCount = employeeRepository.countByDepartment_Id(id);
        //돌려주기
        return DepartmentDto.from(dept, employeeCount);

    }

    //삭제
    //소속된 직원이 없는 경우에만 삭제할 수 있다.
    @Transactional
    public void delete(Long id){
        Department dept = getDepartmentOrThrow(id);
        if(employeeRepository.existsByDepartment_Id(id)){
            throw new IllegalArgumentException("부서에 직원이 존재하고 있어 삭제를 할 수 없습니다.");
        }
        departmentRepository.delete(dept);

    }
    //조회
    @Transactional(readOnly = true)
    public DepartmentDto findById(Long id){
        Department dept = getDepartmentOrThrow(id);
        Long employeeCount = employeeRepository.countByDepartment_Id(id);
        return DepartmentDto.from(dept,employeeCount);
    }
    //id를 주면 부서를 찾아서 돌려주고, 없으면 예외를 던지는 도우미
    private Department getDepartmentOrThrow(Long id){
        return departmentRepository.findById(id).orElseThrow(()-> new IllegalArgumentException("존재하지 않는 부서입니다. ID ="+id));

    }

}