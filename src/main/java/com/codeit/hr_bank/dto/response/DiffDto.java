package com.codeit.hr_bank.dto.response;

/**
 * 직원 정보 변경 내용 1건 (상세 조회용)
 * - 어떤 필드가 무엇에서 무엇으로 바뀌었는지를 나타냄
 * - 예: 직함 "사원" → "대리"
 */
public record DiffDto(
        String propertyName,  // 변경된 속성 이름 (예: "직함")
        String before,        // 수정 전 값 (예: "사원"), 등록(CREATED) 이력이면 null
        String after          // 수정 후 값 (예: "대리"), 삭제(DELETED) 이력이면 null
) {}