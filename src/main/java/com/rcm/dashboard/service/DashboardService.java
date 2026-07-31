package com.rcm.dashboard.service;

import com.rcm.dashboard.dto.response.DashboardSummaryResponse;

import java.time.LocalDate;

public interface DashboardService {

    DashboardSummaryResponse getSummary(LocalDate startDate, LocalDate endDate);
}
