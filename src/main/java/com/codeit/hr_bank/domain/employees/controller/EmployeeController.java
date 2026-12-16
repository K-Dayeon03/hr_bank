package com.codeit.hr_bank.domain.employees.controller;

import com.codeit.hr_bank.domain.employees.dto.request.EmployeeCreateRequest;
import com.codeit.hr_bank.domain.employees.dto.request.EmployeeUpdateRequest;
import com.codeit.hr_bank.domain.employees.dto.response.EmployeeDto;
import com.codeit.hr_bank.domain.employees.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<EmployeeDto> create(@Valid @RequestPart("employee") EmployeeCreateRequest request,
                                              @RequestPart(value = "profile", required = false) MultipartFile profile){
        EmployeeDto created = employeeService.create(request, profile);

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    @PatchMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<EmployeeDto> update(
            @PathVariable Long id,
            @Valid @RequestPart("employee") EmployeeUpdateRequest request,           // JSON 칸
            @RequestPart(value = "profile", required = false) MultipartFile profile  // 사진 칸 (선택)
    ) {
        EmployeeDto updated = employeeService.update(id, request, profile);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        employeeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeDto> findById(@PathVariable Long id){
        EmployeeDto emp = employeeService.findById(id);
        return ResponseEntity.ok(emp);
    }
}
