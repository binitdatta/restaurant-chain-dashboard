package com.rcm.dashboard.service.impl;

import com.rcm.dashboard.dto.response.EmployeeResponse;
import com.rcm.dashboard.dto.search.EmployeeSearchCriteria;
import com.rcm.dashboard.entity.Employee;
import com.rcm.dashboard.exception.ResourceNotFoundException;
import com.rcm.dashboard.mapper.EmployeeMapper;
import com.rcm.dashboard.repository.EmployeeRepository;
import com.rcm.dashboard.service.EmployeeService;
import com.rcm.dashboard.specification.EmployeeSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;

    @Override
    public Page<EmployeeResponse> search(EmployeeSearchCriteria criteria, Pageable pageable) {
        return employeeRepository.findAll(EmployeeSpecifications.fromCriteria(criteria), pageable)
                .map(employeeMapper::toResponse);
    }

    @Override
    public EmployeeResponse getById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        return employeeMapper.toResponse(employee);
    }
}
