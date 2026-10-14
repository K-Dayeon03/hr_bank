package com.codeit.hr_bank.domain;

/**
 * 직원 정보 수정 이력 유형
 */
public enum ChangeLogType {
    CREATED,   // 직원 등록
    UPDATED,   // 직원 정보 수정
    DELETED    // 직원 삭제
}