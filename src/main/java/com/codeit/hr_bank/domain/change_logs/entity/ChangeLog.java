package com.codeit.hr_bank.domain.change_logs.entity;

import com.codeit.hr_bank.global.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "change_logs")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class ChangeLog extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String employeeNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ChangeLogType type; //유형(직원 추가, 정보 수정, 직원 삭제)

    @Column
    private String memo;

    @Column
    private String ipAddress; //ip주소


    public ChangeLog(String employeeNumber, ChangeLogType type, String memo, String ipAddress) {
        this.employeeNumber = employeeNumber;
        this.type = type;
        this.memo = memo;
        this.ipAddress = ipAddress;
    }

}
