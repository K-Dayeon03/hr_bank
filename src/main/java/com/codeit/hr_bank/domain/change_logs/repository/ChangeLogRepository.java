package com.codeit.hr_bank.domain.change_logs.repository;

import com.codeit.hr_bank.domain.change_logs.entity.ChangeLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

//수정 이력 DB 접근
public interface ChangeLogRepository extends JpaRepository<ChangeLog, Long>,
        JpaSpecificationExecutor<ChangeLog> {
}
