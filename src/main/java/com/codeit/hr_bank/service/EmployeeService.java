package com.codeit.hr_bank.service;

import com.codeit.hr_bank.domain.Employee;
import com.codeit.hr_bank.dto.request.EmployeeCreateRequest;
import com.codeit.hr_bank.dto.request.EmployeeUpdateRequest;
import com.codeit.hr_bank.dto.response.EmployeeDto;
import com.codeit.hr_bank.exception.BusinessException;
import com.codeit.hr_bank.exception.ErrorCode;
import com.codeit.hr_bank.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeService {
}
