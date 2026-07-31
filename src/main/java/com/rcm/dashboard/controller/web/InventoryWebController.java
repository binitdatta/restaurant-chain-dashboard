package com.rcm.dashboard.controller.web;

import com.rcm.dashboard.dto.response.InventoryItemResponse;
import com.rcm.dashboard.dto.search.InventorySearchCriteria;
import com.rcm.dashboard.repository.RestaurantRepository;
import com.rcm.dashboard.service.InventoryService;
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
public class InventoryWebController {

    private final InventoryService inventoryService;
    private final RestaurantRepository restaurantRepository;

    private static final String[] CATEGORIES = {"Protein", "Produce", "Dairy", "Dry Goods", "Beverage"};

    @GetMapping("/inventory")
    public String list(
            @RequestParam(required = false) Long restaurantId,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String itemName,
            @RequestParam(required = false) Boolean belowThresholdOnly,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        InventorySearchCriteria criteria = InventorySearchCriteria.builder()
                .restaurantId(restaurantId).category(category).itemName(itemName)
                .belowThresholdOnly(belowThresholdOnly)
                .build();

        Page<InventoryItemResponse> results = inventoryService.search(
                criteria, PageRequest.of(page, 20, Sort.by("itemName").ascending()));

        model.addAttribute("results", results);
        model.addAttribute("criteria", criteria);
        model.addAttribute("restaurants", restaurantRepository.findAll());
        model.addAttribute("categories", CATEGORIES);
        model.addAttribute("activePage", "inventory");
        model.addAttribute("extraQuery", QueryStringBuilder.create()
                .add("restaurantId", restaurantId).add("category", category)
                .add("itemName", itemName).add("belowThresholdOnly", belowThresholdOnly)
                .build());
        return "inventory";
    }
}
