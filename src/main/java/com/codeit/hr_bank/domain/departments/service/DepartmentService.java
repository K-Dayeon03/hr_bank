package com.codeit.hr_bank.domain.departments.service;

import com.codeit.hr_bank.domain.departments.dto.request.DepartmentCreateRequest;
import com.codeit.hr_bank.domain.departments.dto.request.DepartmentSearchRequest;
import com.codeit.hr_bank.domain.departments.dto.request.DepartmentUpdateRequest;
import com.codeit.hr_bank.domain.departments.dto.response.DepartmentDto;
import com.codeit.hr_bank.domain.departments.entity.Department;
import com.codeit.hr_bank.domain.departments.repository.DepartmentRepository;
import com.codeit.hr_bank.domain.departments.repository.DepartmentSpecification;
import com.codeit.hr_bank.domain.employees.repository.EmployeeRepository;
import com.codeit.hr_bank.global.dto.response.CursorPageResponse;
import com.codeit.hr_bank.global.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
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
        return departmentRepository.findById(id).orElseThrow(()-> new NotFoundException("존재하지 않는 부서입니다. ID ="+id));

    }


    //목록 조회(커서 페이지 네이션)
    @Transactional(readOnly = true)
    public CursorPageResponse<DepartmentDto> findAll(DepartmentSearchRequest request){
        //1. 정렬 기준 정하기 : name이 아니면 전부 establishedDate로 (Specification과 똑같이 맞춘다.)
        String sortField = "name".equals(request.sortField()) ? "name" : "establishedDate";
        Sort.Direction direction = request.isAsc()?
                Sort.Direction.ASC:
                Sort.Direction.DESC;

        //2. 정렬 : 정렬값이 같으면 id로 한 번 더 ( 커서 조건의 id 비교와 짝)
        Sort sort = Sort.by(direction, sortField).and(Sort.by(direction, "id"));
        //3. 조건 조립 : 검색 조건 + 커서 조건
        Specification<Department> spec = DepartmentSpecification.nameOrDescriptionContains(
                request.nameOrDescription())

                .and(DepartmentSpecification.afterCursor(request));

        //4. size보다 1개 더 가져오기 -> 남는 1개로 다음 페이지 여부 판단
        int size = request.size();
        List<Department> found = departmentRepository
                .findAll(spec, PageRequest.of(0, size + 1, sort))
                .getContent();

        boolean hasNext = found.size() > size;
        List<Department> pageItems = hasNext ? found.subList(0, size) : found;  // 보여줄 건 size개만

        // 5) 엔티티 → DTO (부서마다 직원 수 세기)
        //N+1 문제 나타남
        List<DepartmentDto> content = pageItems.stream()
                .map(d -> DepartmentDto.from(d, employeeRepository.countByDepartment_Id(d.getId())))
                .toList();

        // 6) 책갈피: 다음 페이지가 있을 때만 마지막 요소 기준으로
        String nextCursor = null;
        Long nextIdAfter = null;
        if (hasNext) {
            Department last = pageItems.get(pageItems.size() - 1);
            nextIdAfter = last.getId();
            nextCursor = "name".equals(sortField)
                    ? last.getName()
                    : last.getEstablishedDate().toString();  // "2020-01-01" 글자로
        }

        // 7) 전체 개수: 검색 조건만! (커서 조건은 빼야 페이지가 넘어가도 숫자가 안 변함)
        long totalElements = departmentRepository.count(
                DepartmentSpecification.nameOrDescriptionContains(request.nameOrDescription()));

        return new CursorPageResponse<>(content, nextCursor, nextIdAfter, size, totalElements, hasNext);
    }

}