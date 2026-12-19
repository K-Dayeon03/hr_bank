package com.codeit.hr_bank.domain.change_logs.dto.response;

import com.codeit.hr_bank.domain.change_logs.entity.ChangeLog;
import com.codeit.hr_bank.domain.change_logs.entity.ChangeLogType;

import java.time.LocalDateTime;

public record ChangeLogDto (
        //직원 정보 수정 이력(목록 조회용)
        Long id, //이력 아이디
        ChangeLogType type, //유형
        String employeeNumber, //직원 사번
        String memo, //메모 내용
        String ipAddress, //ip 주소
        LocalDateTime at //수정 일시
) {
    public static ChangeLogDto from(ChangeLog changeLog){
        return new ChangeLogDto(
                changeLog.getId(),
                changeLog.getType(),
                changeLog.getEmployeeNumber(),
                changeLog.getMemo(),
                changeLog.getIpAddress(),
                changeLog.getCreatedAt()
        );
    }
}
