package com.codeit.hr_bank.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 부서 엔터티
 * - id, 생성/수정 시각은 BaseEntity에서 상속
 * - employeeCount(소속 직원 수)는 저장하지 않고 조회 시 직원 테이블에서 계산
 */
@Getter
@Entity
@Table(name = "departments")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Department extends BaseEntity {

    @Column(nullable = false, unique = true, length = 100)
    private String name;               // 부서명 (중복 불가)

    @Column(columnDefinition = "TEXT")
    private String description;        // 부서 설명

    @Column(nullable = false)
    private LocalDate establishedDate; // 설립일

    /** 부서 생성 */
    @Builder
    public Department(String name, String description, LocalDate establishedDate) {
        this.name = name;
        this.description = description;
        this.establishedDate = establishedDate;
    }

    /**
     * 부서 정보 수정 (부분 수정)
     * - null이 아닌 값만 변경
     */
    public void update(String name, String description, LocalDate establishedDate) {
        if (name != null) this.name = name;
        if (description != null) this.description = description;
        if (establishedDate != null) this.establishedDate = establishedDate;
    }
}