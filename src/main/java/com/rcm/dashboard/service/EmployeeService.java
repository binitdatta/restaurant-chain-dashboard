package com.rcm.dashboard.service;

import com.rcm.dashboard.dto.response.EmployeeResponse;
import com.rcm.dashboard.dto.search.EmployeeSearchCriteria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EmployeeService {

    Page<EmployeeResponse> search(EmployeeSearchCriteria criteria, Pageable pageable);

    EmployeeResponse getById(Long id);
}
