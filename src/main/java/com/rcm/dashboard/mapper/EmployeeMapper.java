package com.rcm.dashboard.mapper;

import com.rcm.dashboard.dto.response.EmployeeResponse;
import com.rcm.dashboard.entity.Employee;
import org.springframework.stereotype.Component;

@Component
public class EmployeeMapper {

    public EmployeeResponse toResponse(Employee employee) {
        if (employee == null) {
            return null;
        }
        return EmployeeResponse.builder()
                .id(employee.getId())
                .fullName(employee.getFullName())
                .email(employee.getEmail())
                .phone(employee.getPhone())
                .jobRole(employee.getJobRole() != null ? employee.getJobRole().name() : null)
                .restaurantId(employee.getRestaurant() != null ? employee.getRestaurant().getId() : null)
                .restaurantName(employee.getRestaurant() != null ? employee.getRestaurant().getName() : null)
                .hireDate(employee.getHireDate())
                .hourlyRate(employee.getHourlyRate())
                .active(employee.getActive())
                .build();
    }
}
