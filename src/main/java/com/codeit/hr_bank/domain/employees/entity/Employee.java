package com.codeit.hr_bank.domain.employees.entity;

import com.codeit.hr_bank.domain.departments.entity.Department;
import com.codeit.hr_bank.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "employees")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Employee extends BaseEntity {
    //아이디
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //이름: 필수
    @Column(nullable = false)
    private String name;

    //이메일: 필수 + 다른 직원과 중복 불가 (요구사항)
    @Column(nullable = false, unique = true)
    private String email;

    //사원번호
    @Column(nullable = false, unique = true)
    private String employeeNumber;

    //부서
    @JoinColumn(name = "department_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY) //기본이 즉시로딩
    /**
     * 직원 100명을 조회하면 부서도 무조건 같이 가져온다.
     * 부서 정보가 필요없는 화면에서도 불러오기 떄문에 데이터가 많아지면 쿼리가
     * 폭발하는 문제(N+1)문제의 원인이된다.
     * LAZY로 두면 부서는 실제로 꺼내쓸 때 가져와가 된다.
     */
    private Department department;

    //직함
    @Column(nullable = false)
    private String position;

    //입사일
    @Column(nullable = false)
    private LocalDate hireDate;

    //재직상태
    @Enumerated(EnumType.STRING) //DB에 "ACTIVE" 같은 글자로 저장
    @Column(nullable = false)
    private EmployeeStatus status;

    //프로필 이미지 아이디
    @Column
    private Long profileImageId;

    //생성자
    //ID는 DB에서 자동으로 생성하므로 받지 않는다.
    public Employee(String name, String email, String employeeNumber, Department department, String position, LocalDate hireDate, Long profileImageId) {
        this.name = name;
        this.email = email;
        this.employeeNumber = employeeNumber;
        this.department = department;
        this.position = position;
        this.hireDate = hireDate;
        this.status = EmployeeStatus.ACTIVE;
        this.profileImageId = profileImageId;
    }

    // PATCH 수정: null로 들어온 값은 바꾸지 않는다.
    // 사원 번호는 요구사항상 수정 불가 → 파라미터에 넣지 않음
    public void update(String name, String email, Department department,
                       String position, LocalDate hireDate, EmployeeStatus status) {
        if (name != null) {
            this.name = name;
        }
        if (email != null) {
            this.email = email;
        }
        if (department != null) {
            this.department = department;
        }
        if (position != null) {
            this.position = position;
        }
        if (hireDate != null) {
            this.hireDate = hireDate;
        }
        if (status != null) {
            this.status = status;
        }
    }

    //프로필 사진 번호표 교체(사진을 바꿀 때만 사용)
    public void changeProfileImage(Long profileImageId){
        this.profileImageId = profileImageId;
    }
}
