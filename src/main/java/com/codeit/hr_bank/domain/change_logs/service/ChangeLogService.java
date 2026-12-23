package com.codeit.hr_bank.domain.change_logs.service;
//이력 남기기

import com.codeit.hr_bank.domain.change_logs.entity.ChangeLog;
import com.codeit.hr_bank.domain.change_logs.entity.ChangeLogDiff;
import com.codeit.hr_bank.domain.change_logs.entity.ChangeLogType;
import com.codeit.hr_bank.domain.change_logs.repository.ChangeLogDiffRepository;
import com.codeit.hr_bank.domain.change_logs.repository.ChangeLogRepository;
import com.codeit.hr_bank.domain.employees.dto.response.EmployeeDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * EmployeeService가 등록, 수정, 삭제를 끝낸 뒤, ChangeLogService.recode를 부른다.
 */

@Service
@RequiredArgsConstructor
public class ChangeLogService {
    private final ChangeLogRepository changeLogRepository;
    private final ChangeLogDiffRepository changeLogDiffRepository;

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

    }

    private void saveDiff(ChangeLog changeLog, String propertyName, String before, String after) {
        changeLogDiffRepository.save(new ChangeLogDiff(changeLog, propertyName, before, after));
        
    }
}
