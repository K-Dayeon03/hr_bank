package com.codeit.hr_bank.domain.departments.controller;

import com.codeit.hr_bank.domain.departments.dto.request.DepartmentCreateRequest;
import com.codeit.hr_bank.domain.departments.dto.request.DepartmentSearchRequest;
import com.codeit.hr_bank.domain.departments.dto.request.DepartmentUpdateRequest;
import com.codeit.hr_bank.domain.departments.dto.response.DepartmentDto;
import com.codeit.hr_bank.domain.departments.service.DepartmentService;
import com.codeit.hr_bank.global.dto.response.CursorPageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;
    //손님 요청(request) → 컨트롤러 → 서비스(create) → DB 저장 → DepartmentDto 돌아옴(created) → 응답
    @PostMapping
    public ResponseEntity<DepartmentDto> create(@Valid @RequestBody DepartmentCreateRequest request) {
        DepartmentDto created = departmentService.create(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    //서비스에서도 2개를 받으니깐 컨트롤러에서도 2개를 받아야한다.
    @PatchMapping("/{id}")
    public ResponseEntity<DepartmentDto> update(@PathVariable Long id, @Valid @RequestBody DepartmentUpdateRequest request){
        DepartmentDto updated = departmentService.update(id,request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        departmentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DepartmentDto> findById(@PathVariable Long id){
        DepartmentDto dept = departmentService.findById(id);
        return ResponseEntity.ok(dept);
    }

    //목록 조회: ?뒤의 검색 조건을 받아서 커서 페이지로 돌려줌
    @GetMapping
    public ResponseEntity<CursorPageResponse<DepartmentDto>> findAll(@Valid @ModelAttribute DepartmentSearchRequest request) {
        CursorPageResponse<DepartmentDto> result = departmentService.findAll(request);  // 요리 받기
        return ResponseEntity.ok(result);
    }
}
