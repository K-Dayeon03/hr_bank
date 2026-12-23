package com.codeit.hr_bank.domain.employees.service;

import com.codeit.hr_bank.domain.change_logs.service.ChangeLogService;
import com.codeit.hr_bank.domain.departments.entity.Department;
import com.codeit.hr_bank.domain.departments.repository.DepartmentRepository;
import com.codeit.hr_bank.domain.employees.dto.request.EmployeeCreateRequest;
import com.codeit.hr_bank.domain.employees.dto.request.EmployeeUpdateRequest;
import com.codeit.hr_bank.domain.employees.dto.response.EmployeeDto;
import com.codeit.hr_bank.domain.employees.entity.Employee;
import com.codeit.hr_bank.domain.employees.repository.EmployeeRepository;
import com.codeit.hr_bank.domain.files.entity.FileMetadata;
import com.codeit.hr_bank.domain.files.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final FileService fileService;  // ← 파일 저장은 FileService에게 맡김 (디스크 + DB 둘 다)
    private final ChangeLogService changeLogService;

    @Transactional
    public EmployeeDto create(EmployeeCreateRequest request, MultipartFile profile, String ipAddress) {
        if (employeeRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("이미 존재하는 이메일입니다.");
        }

        //2. 부서 아이디로 부서 객체 찾기 -> 없으면 예외
        Department department = getDepartmentOrThrow(request.departmentId());
        //사원번호 만들기 (자동 부여)
        String employeeNumber = generateEmployeeNumber(request.hireDate());
        //4. 프로필 사진은 선택 사항: 있으면 저장하고 id를 받고, 없으면 null
        Long profileImageId = null;

        if (profile != null && !profile.isEmpty()) {
            FileMetadata savedFile = fileService.save(profile);
            profileImageId = savedFile.getId();
        }
        //직원 객체 만들기
        Employee employee = new Employee(request.name(), request.email(), employeeNumber, department,request.position(),request.hireDate(), profileImageId);

        //저장
        Employee saved = employeeRepository.save(employee);

        //응답 DTO 만들기
        EmployeeDto result= EmployeeDto.from(saved);

        //직원 추가 이력 남기기(메모는 요청에서, IP는 컨트롤러가 넘겨준 값)
        changeLogService.recordCreate(result, request.memo(), ipAddress);

        //응답 DTO로 바꿔서 돌려주기
        return result;

    }

    @Transactional
    public EmployeeDto update(Long id, EmployeeUpdateRequest request, MultipartFile profile, String ipAddress){
        Employee emp = getEmployeeOrThrow(id);
        if(employeeRepository.existsByEmailAndIdNot(request.email(), id)){
            throw new IllegalArgumentException("이미 존재하는 이메일입니다.");
        }

        EmployeeDto before = EmployeeDto.from(emp); //바꾸기 전 찍어둠

        //2. 부서 아이디로 부서 객체 찾기 -> 없으면 예외
        Department department = getDepartmentOrThrow(request.departmentId());
        //값 바꾸기
        emp.update(request.name(), request.email(),department, request.position(), request.hireDate(),request.status());

        //새 사진이 왔을 때만 사진 교체
        if(profile != null && !profile.isEmpty()){
            Long beforeProfileImageId = emp.getProfileImageId();
            FileMetadata newFile = fileService.save(profile);
            emp.changeProfileImage(newFile.getId());

            if(beforeProfileImageId != null){
                fileService.delete(beforeProfileImageId);
            }
        }
        EmployeeDto after = EmployeeDto.from(emp); //바꾼 후 모습

        changeLogService.recordUpdate(before, after, request.memo(), ipAddress);
        return after;                                  // ← 응답으로도 재사용
    }

    /*
     * 직원 삭제
     * - 프로필 사진이 있으면 사진(디스크 파일 + 메타 정보)도 함께 삭제
     */
    @Transactional
    public void delete(Long id, String ipAddress) {
        Employee emp = getEmployeeOrThrow(id);

        // 지우기 전에 사진 번호표를 먼저 챙겨둠 (직원을 지우면 못 꺼내니까)
        Long profileImageId = emp.getProfileImageId();

        EmployeeDto deleted = EmployeeDto.from(emp);
        // 1. 직원 삭제 (사진을 가리키는 쪽부터 지운다)
        employeeRepository.delete(emp);

        // 2. 사진이 있었다면 사진도 삭제 (파일 일은 FileService에게 맡김)
        if (profileImageId != null) {
            fileService.delete(profileImageId);
        }

        //3. 직원 삭제 이력 남기기
        /*
        * 왜 지우기 전에 찍어둬요? delete 후에는 직원이 DB에서 사라져요. 그 뒤에 emp에서 이름을 꺼내려 하면 "이미 지워진 직원"이라 믿을 수 없어요.
        * 그래서 사라지기 전 모습을 DTO(복사본)로 남겨두고 그걸로 이력을 써요.
        * */

        changeLogService.recordDelete(deleted, ipAddress);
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
