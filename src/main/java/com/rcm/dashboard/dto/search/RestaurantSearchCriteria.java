package com.rcm.dashboard.dto.search;

import com.rcm.dashboard.entity.enums.RestaurantStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Search / filter criteria bound from the tabular restaurant search screen.
 * All fields optional — null / blank fields are simply omitted from the query.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestaurantSearchCriteria {
    private String name;
    private String code;
    private Long regionId;
    private String city;
    private String state;
    private RestaurantStatus status;
}
