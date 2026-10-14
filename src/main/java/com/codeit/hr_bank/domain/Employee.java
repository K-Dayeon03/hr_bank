package com.codeit.hr_bank.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 직원 엔터티
 * - id, 생성/수정 시각은 BaseEntity에서 상속
 */
@Getter
@Entity
@Table(name = "employees")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Employee extends BaseEntity {

    @Column(nullable = false, length = 50)
    private String name;                 // 직원 이름

    @Column(nullable = false, unique = true)
    private String email;                // 이메일 (중복 불가)

    @Column(nullable = false, unique = true)
    private String employeeNumber;       // 사원번호 (서버 생성, 중복 불가)

    @ManyToOne(fetch = FetchType.LAZY)   // 직원 N : 부서 1
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;       // 소속 부서

    @Column(nullable = false)
    private String position;             // 직함

    @Column(nullable = false)
    private LocalDate hireDate;          // 입사일

    @Enumerated(EnumType.STRING)         // DB에 "ACTIVE" 같은 문자열로 저장
    @Column(nullable = false)
    private EmployeeStatus status;       // 재직 상태

    @Column
    private Long profileImageId;         // 프로필 이미지 ID (선택)

    @Column(columnDefinition = "TEXT")
    private String memo;                 // 메모 (선택)

    /**
     * 직원 생성
     * - status는 요청으로 받지 않고 항상 ACTIVE(재직중)로 시작
     * - employeeNumber는 Service에서 생성해서 전달
     */
    @Builder
    public Employee(
            String name,
            String email,
            String employeeNumber,
            Department department,
            String position,
            LocalDate hireDate,
            Long profileImageId,
            String memo
    ) {
        this.name = name;
        this.email = email;
        this.employeeNumber = employeeNumber;
        this.department = department;
        this.position = position;
        this.hireDate = hireDate;
        this.status = EmployeeStatus.ACTIVE;   // 등록 시 기본값
        this.profileImageId = profileImageId;
        this.memo = memo;
    }

    /**
     * 직원 정보 수정 (부분 수정)
     * - null이 아닌 값만 변경, null이면 기존 값 유지
     * - 사원번호는 변경 불가이므로 파라미터에 없음
     */
    public void update(
            String name,
            String email,
            Department department,
            String position,
            LocalDate hireDate,
            EmployeeStatus status,
            String memo
    ) {
        if (name != null) this.name = name;
        if (email != null) this.email = email;
        if (department != null) this.department = department;
        if (position != null) this.position = position;
        if (hireDate != null) this.hireDate = hireDate;
        if (status != null) this.status = status;
        if (memo != null) this.memo = memo;
    }

    /**
     * 프로필 이미지 변경
     * - 이미지 교체는 파일 저장과 함께 일어나므로 별도 메서드로 분리
     */
    public void changeProfileImage(Long profileImageId) {
        this.profileImageId = profileImageId;
    }
}