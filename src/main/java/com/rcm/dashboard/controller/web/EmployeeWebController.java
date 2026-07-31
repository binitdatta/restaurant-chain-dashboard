package com.rcm.dashboard.controller.web;

import com.rcm.dashboard.dto.response.EmployeeResponse;
import com.rcm.dashboard.dto.search.EmployeeSearchCriteria;
import com.rcm.dashboard.entity.enums.EmployeeRole;
import com.rcm.dashboard.repository.RestaurantRepository;
import com.rcm.dashboard.service.EmployeeService;
import com.rcm.dashboard.util.QueryStringBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class EmployeeWebController {

    private final EmployeeService employeeService;
    private final RestaurantRepository restaurantRepository;

    @GetMapping("/employees")
    public String list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long restaurantId,
            @RequestParam(required = false) EmployeeRole jobRole,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        EmployeeSearchCriteria criteria = EmployeeSearchCriteria.builder()
                .name(name).restaurantId(restaurantId).jobRole(jobRole).active(active)
                .build();

        Page<EmployeeResponse> results = employeeService.search(
                criteria, PageRequest.of(page, 20, Sort.by("lastName").ascending()));

        model.addAttribute("results", results);
        model.addAttribute("criteria", criteria);
        model.addAttribute("restaurants", restaurantRepository.findAll());
        model.addAttribute("jobRoles", EmployeeRole.values());
        model.addAttribute("activePage", "employees");
        model.addAttribute("extraQuery", QueryStringBuilder.create()
                .add("name", name).add("restaurantId", restaurantId)
                .add("jobRole", jobRole).add("active", active)
                .build());
        return "employees";
    }
}
