package com.rcm.dashboard.mapper;

import com.rcm.dashboard.dto.response.RestaurantResponse;
import com.rcm.dashboard.entity.Restaurant;
import org.springframework.stereotype.Component;

/**
 * Hand-written entity <-> DTO mapper. No AutoMapper / MapStruct is used in this
 * codebase by team convention — mappings stay explicit and easy to trace.
 */
@Component
public class RestaurantMapper {

    public RestaurantResponse toResponse(Restaurant restaurant) {
        if (restaurant == null) {
            return null;
        }
        return RestaurantResponse.builder()
                .id(restaurant.getId())
                .name(restaurant.getName())
                .code(restaurant.getCode())
                .regionId(restaurant.getRegion() != null ? restaurant.getRegion().getId() : null)
                .regionName(restaurant.getRegion() != null ? restaurant.getRegion().getName() : null)
                .addressLine1(restaurant.getAddressLine1())
                .city(restaurant.getCity())
                .state(restaurant.getState())
                .zipCode(restaurant.getZipCode())
                .phone(restaurant.getPhone())
                .status(restaurant.getStatus() != null ? restaurant.getStatus().name() : null)
                .openedDate(restaurant.getOpenedDate())
                .seatingCapacity(restaurant.getSeatingCapacity())
                .managerName(restaurant.getManager() != null ? restaurant.getManager().getFullName() : null)
                .build();
    }
}
