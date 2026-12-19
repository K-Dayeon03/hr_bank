package com.codeit.hr_bank.domain.change_logs.repository;

import com.codeit.hr_bank.domain.change_logs.entity.ChangeLogDiff;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// 변경 상세 내용 DB 접근
public interface ChangeLogDiffRepository extends JpaRepository<ChangeLogDiff, Long> {

    List<ChangeLogDiff> findByChangeLog_Id(Long changeLogId);

}
