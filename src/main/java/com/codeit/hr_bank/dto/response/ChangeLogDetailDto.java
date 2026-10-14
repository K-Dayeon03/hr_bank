package com.codeit.hr_bank.dto.response;

import com.codeit.hr_bank.domain.ChangeLogType;

import java.time.Instant;
import java.util.List;

public record ChangeLogDetailDto(
        //직원 정보 수정 이력 상세(상세 조회용)
        Long id, //이력 id
        ChangeLogType type, //유형(직원 추가, 정보 수정, 직원 삭제)
        String employeeNumber,//직원 사번
        String memo, //내용
        String ipAddress, //ip 주소
        Instant at, //수정 일시
        String employeeName, //직원 이름
        Long profileImageId, //프로필 이미지 ID,
        List<DiffDto> diffs      // 변경 상세 내용 (array<object> → List<DiffDto>)

) {
}
