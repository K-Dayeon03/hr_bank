package com.codeit.hr_bank.global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
// JPA Auditing 기능을 켜는 설정
// 이게 없으면 @CreatedDate, @LastModifiedDate가 동작하지 않고 시간이 null로 들어간다.
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}
