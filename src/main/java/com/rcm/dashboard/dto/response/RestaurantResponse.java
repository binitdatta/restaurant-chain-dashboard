package com.rcm.dashboard.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestaurantResponse {
    private Long id;
    private String name;
    private String code;
    private String regionName;
    private Long regionId;
    private String addressLine1;
    private String city;
    private String state;
    private String zipCode;
    private String phone;
    private String status;
    private LocalDate openedDate;
    private Integer seatingCapacity;
    private String managerName;
}
