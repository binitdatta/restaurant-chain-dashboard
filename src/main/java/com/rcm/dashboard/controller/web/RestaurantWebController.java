package com.rcm.dashboard.controller.web;

import com.rcm.dashboard.dto.response.RestaurantResponse;
import com.rcm.dashboard.dto.search.RestaurantSearchCriteria;
import com.rcm.dashboard.entity.enums.RestaurantStatus;
import com.rcm.dashboard.repository.RegionRepository;
import com.rcm.dashboard.service.RestaurantService;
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
public class RestaurantWebController {

    private final RestaurantService restaurantService;
    private final RegionRepository regionRepository;

    @GetMapping("/restaurants")
    public String list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) Long regionId,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) RestaurantStatus status,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        RestaurantSearchCriteria criteria = RestaurantSearchCriteria.builder()
                .name(name).code(code).regionId(regionId).city(city).state(state).status(status)
                .build();

        Page<RestaurantResponse> results = restaurantService.search(
                criteria, PageRequest.of(page, 15, Sort.by("name").ascending()));

        model.addAttribute("results", results);
        model.addAttribute("criteria", criteria);
        model.addAttribute("regions", regionRepository.findAll());
        model.addAttribute("statuses", RestaurantStatus.values());
        model.addAttribute("activePage", "restaurants");
        model.addAttribute("extraQuery", QueryStringBuilder.create()
                .add("name", name).add("code", code).add("regionId", regionId)
                .add("city", city).add("state", state).add("status", status)
                .build());
        return "restaurants";
    }
}
