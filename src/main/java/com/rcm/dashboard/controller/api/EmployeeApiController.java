package com.rcm.dashboard.controller.api;

import com.rcm.dashboard.dto.response.EmployeeResponse;
import com.rcm.dashboard.dto.search.EmployeeSearchCriteria;
import com.rcm.dashboard.entity.enums.EmployeeRole;
import com.rcm.dashboard.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
public class EmployeeApiController {

    private final EmployeeService employeeService;

    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER','REGIONAL_MANAGER','ADMIN')")
    public ResponseEntity<Page<EmployeeResponse>> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long restaurantId,
            @RequestParam(required = false) EmployeeRole jobRole,
            @RequestParam(required = false) Boolean active,
            @PageableDefault(size = 20, sort = "lastName") Pageable pageable) {

        EmployeeSearchCriteria criteria = EmployeeSearchCriteria.builder()
                .name(name).restaurantId(restaurantId).jobRole(jobRole).active(active)
                .build();

        return ResponseEntity.ok(employeeService.search(criteria, pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER','REGIONAL_MANAGER','ADMIN')")
    public ResponseEntity<EmployeeResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.getById(id));
    }
}
