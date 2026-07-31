package com.rcm.dashboard.controller.web;

import com.rcm.dashboard.repository.RegionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Renders the Thymeleaf landing dashboard. Actual chart data is fetched
 * client-side from /api/v1/dashboard/summary using the browser's session
 * (the OAuth2 client filter attaches the bearer token transparently via
 * the resource-server-facing fetch wrapper in dashboard.js).
 */
@Controller
@RequiredArgsConstructor
public class DashboardWebController {

    private final RegionRepository regionRepository;

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("regions", regionRepository.findAll());
        model.addAttribute("activePage", "dashboard");
        return "dashboard";
    }
}
