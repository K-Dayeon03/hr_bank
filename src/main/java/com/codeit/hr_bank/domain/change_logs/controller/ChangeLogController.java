package com.codeit.hr_bank.domain.change_logs.controller;

import com.codeit.hr_bank.domain.change_logs.dto.response.ChangeLogDetailDto;
import com.codeit.hr_bank.domain.change_logs.service.ChangeLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/change-logs")
public class ChangeLogController {

    private final ChangeLogService changeLogService;

    //이력 상세 조회
    @GetMapping("/{id}")
    public ResponseEntity<ChangeLogDetailDto> findDetail(@PathVariable Long id){
        return ResponseEntity.ok(changeLogService.findDetail(id));
    }
}
