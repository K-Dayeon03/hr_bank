package com.codeit.hr_bank.domain.departments.entity;

import com.codeit.hr_bank.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "departments")
public class Department extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // 이름은 꼭 있어야 하고, 다른 부서와 같으면 안 됨
    @Column(nullable = false, unique = true)
    private String name;

    @Column
    private String description;

    @Column(nullable = false) // 설립일은 정렬 기준이라 꼭 있어야 함
    private LocalDate establishedDate;

    //생성자
    //ID는 DB에서 자동으로 생성하므로 받지 않는다.
    public Department(String name, String description, LocalDate establishedDate) {
        this.name = name;
        this.description = description;
        this.establishedDate = establishedDate;
    }

    // PATCH 수정: null로 들어온 값은 바꾸지 않는다.
    public void update(String name, String description, LocalDate establishedDate) {
        if (name != null) {
            this.name = name;
        }
        if (description != null) {
            this.description = description;
        }

        if (establishedDate != null) {
            this.establishedDate = establishedDate;
        }
    }


}
