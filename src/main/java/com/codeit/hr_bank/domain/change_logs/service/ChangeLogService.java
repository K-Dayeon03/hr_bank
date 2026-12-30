package com.codeit.hr_bank.domain.change_logs.service;
//이력 남기기

import com.codeit.hr_bank.domain.change_logs.dto.request.ChangeLogSearchRequest;
import com.codeit.hr_bank.domain.change_logs.dto.response.ChangeLogDetailDto;
import com.codeit.hr_bank.domain.change_logs.dto.response.ChangeLogDto;
import com.codeit.hr_bank.domain.change_logs.dto.response.DiffDto;
import com.codeit.hr_bank.domain.change_logs.entity.ChangeLog;
import com.codeit.hr_bank.domain.change_logs.entity.ChangeLogDiff;
import com.codeit.hr_bank.domain.change_logs.entity.ChangeLogType;
import com.codeit.hr_bank.domain.change_logs.repository.ChangeLogDiffRepository;
import com.codeit.hr_bank.domain.change_logs.repository.ChangeLogRepository;
import com.codeit.hr_bank.domain.change_logs.repository.ChangeLogSpecification;
import com.codeit.hr_bank.domain.employees.dto.request.EmployeeSearchRequest;
import com.codeit.hr_bank.domain.employees.dto.response.EmployeeDto;
import com.codeit.hr_bank.domain.employees.entity.Employee;
import com.codeit.hr_bank.domain.employees.repository.EmployeeRepository;
import com.codeit.hr_bank.domain.employees.repository.EmployeeSpecification;
import com.codeit.hr_bank.global.dto.response.CursorPageResponse;
import com.codeit.hr_bank.global.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * EmployeeService가 등록, 수정, 삭제를 끝낸 뒤, ChangeLogService.recode를 부른다.
 */

@Service
@RequiredArgsConstructor
public class ChangeLogService {
    private final ChangeLogRepository changeLogRepository;
    private final ChangeLogDiffRepository changeLogDiffRepository;
    private final EmployeeRepository employeeRepository; //직원 찾기 용
    /**
     * 직원 추가 이력 남기기
     * - 모든 항목을 "전 : 없음(null)-> 후 : 값"으로 기록
     */

    @Transactional
    public void recordCreate(EmployeeDto employee, String memo, String ipAddress){
        //1. 이력 한 건 저장(유형, 사번, ip, 메모 <- 생성자 순서 주의
        ChangeLog changeLog = changeLogRepository.save(new ChangeLog(ChangeLogType.CREATED,
                employee.employeeNumber(), ipAddress,memo));
        //2. 변경 줄 저장(추가라서, before에는 전부 널이다.
        saveDiff(changeLog, "이름", null, employee.name());
        saveDiff(changeLog,"이메일", null, employee.email());
        saveDiff(changeLog,"부서", null, employee.departmentName());
        saveDiff(changeLog,"직함", null, employee.position());
        saveDiff(changeLog,"입사일", null, employee.hireDate().toString());
        saveDiff(changeLog, "상태", null, employee.status().getDescription());  // "재직중"
        if (employee.profileImageId()!= null){
            saveDiff(changeLog, "프로필 이미지", null,employee.profileImageId().toString());
        }
    }
    /**
     * 직원 삭제 이력 남기기
     * - 모든 항목을 "전: 값 -> 후: 없음(null)"으로 기록
     */
    @Transactional
    public void recordDelete(EmployeeDto employee, String ipAddress){
        //memo파라미터 없다.
        //1. 이력 한 건 저장(삭제 요청엔 메모가 없어서 null이다.
        ChangeLog changeLog = changeLogRepository.save(new ChangeLog(ChangeLogType.DELETED,   // ← DELETED
                employee.employeeNumber(), ipAddress, null));                                  // ← memo 자리에 null

        //2. 변경 줄 저장(삭제라서 after는 전부 null)<- before와 after자리가 서로 바뀐다.
        saveDiff(changeLog, "이름", employee.name(), null);
        saveDiff(changeLog, "이메일", employee.email(), null);
        saveDiff(changeLog, "부서", employee.departmentName(), null);
        saveDiff(changeLog, "직함", employee.position(), null);
        saveDiff(changeLog, "입사일", employee.hireDate().toString(), null);
        saveDiff(changeLog, "상태", employee.status().getDescription(), null);
        if(employee.profileImageId() != null){
            saveDiff(changeLog, "프로필 이미지",employee.profileImageId().toString(), null);
        }
    }

    /**
     * 정보 수정 이력 남기기
     *  - 수정 전/후를 비교해서 "바뀐 항목만" 기록
     *  - 바뀐 게 하나도 없으면 이력을 남기지 않음
     */

    @Transactional
    public void recordUpdate(EmployeeDto before, EmployeeDto after, String memo, String ipAddress){
        //1. 이력 객체를 "만들기만" 하고 아직 저장하지 않음
        ChangeLog changeLog = new ChangeLog(ChangeLogType.UPDATED,
                after.employeeNumber(), ipAddress, memo);
        
        //2. 바뀐 항목만 바구니(diffs)에 담기
        List<ChangeLogDiff> diffs = new ArrayList<>();
        addIfChanged(diffs, changeLog, "이름", before.name(), after.name());
        addIfChanged(diffs, changeLog, "이메일", before.email(), after.email());
        addIfChanged(diffs, changeLog, "부서", before.departmentName(), after.departmentName());
        addIfChanged(diffs, changeLog, "직함", before.position(), after.position());
        addIfChanged(diffs, changeLog, "입사일", before.hireDate().toString(), after.hireDate().toString());
        addIfChanged(diffs, changeLog, "상태", before.status().getDescription(), after.status().getDescription());
        //addIfChanged는 String을 받는데 profileImageId는 Long이다. 그리고 사진이 없어서 null상태이면, null에 toString()을 부르면 에러가 난다.
        //String.valueOf(...)도 null을 "null"글자로 바꿔버려서 안된다. null이면 null, 아니면 글자
        addIfChanged(diffs, changeLog, "프로필 이미지",
                before.profileImageId() == null ? null : before.profileImageId().toString(),
                after.profileImageId() == null ? null : after.profileImageId().toString());

        //3. 바뀐 게 없으면 여기서 끝(빈 이력은 남기지 않는다.)
        if (diffs.isEmpty()){
            return ;
        }
        //4. 바뀐 게 있을 때만 이력 + 변경 줄 저장
        changeLogRepository.save(changeLog);

        changeLogDiffRepository.saveAll(diffs);
    }

    /*
    * 이력 상세 조회
    * - 이력 기본 정보 - 변경 상세 내용 + 직원 이름/사진
    * */

    @Transactional(readOnly = true)
    public ChangeLogDetailDto findDetail(Long id){
        //1. 이력 찾기(없으면 예외)
        ChangeLog changeLog = changeLogRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("존재하지 않는 이력입니다. ID ="+ id));

        //2. 이 이력의 변경 줄들 -> diffDto로 변환
        List<DiffDto> diffs = changeLogDiffRepository.findByChangeLog_Id(id).stream()
                .map(DiffDto::from)
                .toList();

        //3. 사번으로 직원 찾기(삭제된 직원이면 비어 있음)
        Optional<Employee> employee = employeeRepository.findByEmployeeNumber(changeLog.getEmployeeNumber());
        String employeeName = employee.map(Employee::getName).orElse(null);
        Long profileImageId = employee.map(Employee::getProfileImageId).orElse(null);

        //4. 조립해서 돌려주기
        return ChangeLogDetailDto.from(changeLog, employeeName, profileImageId, diffs);
    }

    // 값이 다를 때만 바구니에 변경 줄을 담는 도우미
    private void addIfChanged(List<ChangeLogDiff> diffs, ChangeLog changeLog,
                              String propertyName, String before, String after) {
        if (!Objects.equals(before, after)) {
            diffs.add(new ChangeLogDiff(changeLog, propertyName, before, after));
        }
    }

    private void saveDiff(ChangeLog changeLog, String propertyName, String before, String after) {
        changeLogDiffRepository.save(new ChangeLogDiff(changeLog, propertyName, before, after));
        
    }

    //이력 목록 조회(커서 페이지네이션) - diff는 상세에서만, 목록은 ChangeLogDto
    @Transactional(readOnly = true)
    public CursorPageResponse<ChangeLogDto> findAll(ChangeLogSearchRequest request) {
        //1. 정렬 기준 ★ 요청의 "at"은 엔티티에서 "createdAt"
        String sortField = "ipAddress".equals(request.sortField()) ? "ipAddress" : "createdAt";
        Sort.Direction direction = request.isAsc() ? Sort.Direction.ASC : Sort.Direction.DESC;

        //2. 정렬: 정렬값이 같으면 id로 한 번 더
        Sort sort = Sort.by(direction, sortField).and(Sort.by(direction, "id"));

        //3. 조건 조립: 검색 조건(count에도 사용) + 커서 조건
        Specification<ChangeLog> search = searchCondition(request);
        Specification<ChangeLog> spec = search.and(ChangeLogSpecification.afterCursor(request));

        //4. size보다 1개 더 가져오기
        int size = request.size();
        List<ChangeLog> found = changeLogRepository
                .findAll(spec, PageRequest.of(0, size + 1, sort))
                .getContent();

        boolean hasNext = found.size() > size;
        List<ChangeLog> pageItems = hasNext ? found.subList(0, size) : found;

        //5. 엔티티 → DTO ★ 목록용 DTO (diff 없음)
        List<ChangeLogDto> content = pageItems.stream()
                .map(ChangeLogDto::from)
                .toList();

        //6. 책갈피 ★ 정렬 기준 2개
        String nextCursor = null;
        Long nextIdAfter = null;
        if (hasNext) {
            ChangeLog last = pageItems.get(pageItems.size() - 1);
            nextIdAfter = last.getId();
            nextCursor = "ipAddress".equals(sortField)
                    ? last.getIpAddress()
                    : last.getCreatedAt().toString();  // "2026-12-25T23:15:07.123456" 글자로
        }

        //7. 전체 개수: 검색 조건만
        long totalElements = changeLogRepository.count(search);

        return new CursorPageResponse<>(content, nextCursor, nextIdAfter, size, totalElements, hasNext);
    }

    //검색 조건 6개를 한 번에 조립하는 도우미 (목록 조회와 count가 같이 씀)
    private Specification<ChangeLog> searchCondition(ChangeLogSearchRequest request) {
        return ChangeLogSpecification.employeeNumberContains(request.employeeNumber())
                .and(ChangeLogSpecification.typeEquals(request.type()))
                .and(ChangeLogSpecification.memoContains(request.memo()))
                .and(ChangeLogSpecification.ipAddressContains(request.ipAddress()))
                .and(ChangeLogSpecification.atFrom(request.atFrom()))
                .and(ChangeLogSpecification.atTo(request.atTo()));
    }
}
