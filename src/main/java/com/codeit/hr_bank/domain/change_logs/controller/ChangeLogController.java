package com.codeit.hr_bank.domain.change_logs.controller;

import com.codeit.hr_bank.domain.change_logs.dto.request.ChangeLogSearchRequest;
import com.codeit.hr_bank.domain.change_logs.dto.response.ChangeLogDetailDto;
import com.codeit.hr_bank.domain.change_logs.dto.response.ChangeLogDto;
import com.codeit.hr_bank.domain.change_logs.entity.ChangeLog;
import com.codeit.hr_bank.domain.change_logs.service.ChangeLogService;
import com.codeit.hr_bank.domain.departments.dto.request.DepartmentSearchRequest;
import com.codeit.hr_bank.domain.departments.dto.response.DepartmentDto;
import com.codeit.hr_bank.global.dto.response.CursorPageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    
    //이력 목록 조회
    @GetMapping
    public ResponseEntity<CursorPageResponse<ChangeLogDto>> findAll(@Valid @ModelAttribute ChangeLogSearchRequest request) {
        return ResponseEntity.ok(changeLogService.findAll(request));
    }
}
