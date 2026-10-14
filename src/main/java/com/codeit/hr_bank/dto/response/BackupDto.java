package com.codeit.hr_bank.dto.response;

import com.codeit.hr_bank.domain.BackupStatus;

import java.time.Instant;

public record BackupDto(
        //데이터 백업 정보(목록 조회용)
        Long id, //백업 ID
        String worker, //작업자
        Instant startedAt,//시작시간
        Instant endedAt, //종료 시간
        BackupStatus status, //상태
        Long fileId//백업 파일 ID
) {
}
