package com.codeit.hr_bank.global.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Getter //모든 엔터티가 공통으로 물려받는 생성시간/수정 시간
@MappedSuperclass //이 클래스 자체는 테이블이 아니고, 자식 테이블에 컬럼만 물려준다.ㄸ
@EntityListeners(AuditingEntityListener.class) //저장, 수정 순간을 감시하다가 시간을 넣어주는 "감시자"등록
public abstract class BaseEntity {
    // 처음 저장될 때 한 번만 자동 기록
    @CreatedDate
    @Column(nullable = false, updatable = false)  // updatable=false: 한번 들어가면 절대 안 바뀜
    private LocalDateTime createdAt;

    // 수정될 때마다 자동 갱신
    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
