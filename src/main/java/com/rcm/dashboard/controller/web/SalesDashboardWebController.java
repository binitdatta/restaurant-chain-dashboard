package com.rcm.dashboard.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SalesDashboardWebController {

    @GetMapping("/sales-dashboard")
    public String salesDashboard(Model model) {
        model.addAttribute("activePage", "sales-dashboard");
        return "sales-dashboard";
    }
}
