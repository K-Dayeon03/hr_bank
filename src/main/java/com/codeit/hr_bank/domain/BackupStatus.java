package com.codeit.hr_bank.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum BackupStatus {
    IN_PROGRESS("진행중"),
    COMPLETED("완료"),
    FAILED("실패");

    private final String label;
}
