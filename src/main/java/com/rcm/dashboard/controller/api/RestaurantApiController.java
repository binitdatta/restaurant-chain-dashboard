package com.rcm.dashboard.controller.api;

import com.rcm.dashboard.dto.response.RestaurantResponse;
import com.rcm.dashboard.dto.search.RestaurantSearchCriteria;
import com.rcm.dashboard.entity.enums.RestaurantStatus;
import com.rcm.dashboard.service.RestaurantService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST API for restaurant search / lookup. Secured as an OAuth2 Resource Server —
 * callers must present a valid Keycloak-issued JWT bearer token.
 */
@RestController
@RequestMapping("/api/v1/restaurants")
@RequiredArgsConstructor
public class RestaurantApiController {

    private final RestaurantService restaurantService;

    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER','REGIONAL_MANAGER','ADMIN')")
    public ResponseEntity<Page<RestaurantResponse>> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) Long regionId,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) RestaurantStatus status,
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {

        RestaurantSearchCriteria criteria = RestaurantSearchCriteria.builder()
                .name(name).code(code).regionId(regionId).city(city).state(state).status(status)
                .build();

        return ResponseEntity.ok(restaurantService.search(criteria, pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER','REGIONAL_MANAGER','ADMIN')")
    public ResponseEntity<RestaurantResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(restaurantService.getById(id));
    }
}
