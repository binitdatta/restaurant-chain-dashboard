package com.rcm.dashboard.dto.search;

import com.rcm.dashboard.entity.enums.EmployeeRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeSearchCriteria {
    private String name;
    private Long restaurantId;
    private EmployeeRole jobRole;
    private Boolean active;
}
