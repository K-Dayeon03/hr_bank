package com.codeit.hr_bank.domain.change_logs.dto.response;

import com.codeit.hr_bank.domain.change_logs.entity.ChangeLog;
import com.codeit.hr_bank.domain.change_logs.entity.ChangeLogType;

import java.time.LocalDateTime;
import java.util.List;

public record ChangeLogDetailDto(
        //직원 정보 수정 이력 상세(상세 조회용)
        //직원 정보 수정 이력(목록 조회용)
        Long id, //이력 아이디
        ChangeLogType type, //유형
        String employeeNumber, //직원 사번
        String memo, //메모 내용
        String ipAddress, //ip 주소
        LocalDateTime at, //수정 일시
        String employeeName, //직원 이름
        Long profileImageId, //프로필 이미지 id
        List<DiffDto> diffs
) {
    public static ChangeLogDetailDto from(ChangeLog changeLog, String employeeName,
                                          Long profileImageId, List<DiffDto> diffs) {
        return new ChangeLogDetailDto(
                changeLog.getId(),
                changeLog.getType(),
                changeLog.getEmployeeNumber(),
                changeLog.getMemo(),
                changeLog.getIpAddress(),
                changeLog.getCreatedAt(),
                employeeName,     // 밖에서 받은 값
                profileImageId,   // 밖에서 받은 값
                diffs
        );

    }
}


