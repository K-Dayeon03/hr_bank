package com.codeit.hr_bank.global.dto.request;

/**
 * 커서 페이지네이션 공통 요청 규칙
 * - 목록 조회 요청 DTO(record)들이 구현한다
 * - record의 필드 이름이 아래 메서드 이름과 같으면 자동으로 구현됨
 */
public interface CursorPageRequest {
    Long idAfter();         // 이전 페이지 마지막 요소 ID
    String cursor();        // 이전 페이지 마지막 요소의 정렬 값
    Integer size();         // 페이지 크기
    String sortField();     // 정렬 필드
    String sortDirection(); // 정렬 방향

    // 공통 도우미: 오름차순인지
    default boolean isAsc() {
        return "asc".equalsIgnoreCase(sortDirection());
    }
}