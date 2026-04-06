package com.finance.dashboard.controller;

import com.finance.dashboard.dto.ApiResponse;
import com.finance.dashboard.dto.SummaryResponse;
import com.finance.dashboard.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Dashboard summary APIs — all authenticated roles can access these.
 */
@RestController
@RequestMapping("/api/summary")
@PreAuthorize("hasAnyRole('VIEWER','ANALYST','ADMIN')")
public class SummaryController {

    @Autowired
    private DashboardService dashboardService;

    /**
     * GET /api/summary
     * Full dashboard snapshot: totals, category breakdowns,
     * monthly trends (last 6 months), recent activity (last 10 transactions).
     */
    @GetMapping
    public ResponseEntity<ApiResponse<SummaryResponse>> getSummary() {
        return ResponseEntity.ok(ApiResponse.ok(dashboardService.getSummary()));
    }

    /**
     * GET /api/summary/income
     */
    @GetMapping("/income")
    public ResponseEntity<ApiResponse<Double>> getIncome() {
        return ResponseEntity.ok(ApiResponse.ok(dashboardService.getTotalIncome()));
    }

    /**
     * GET /api/summary/expense
     */
    @GetMapping("/expense")
    public ResponseEntity<ApiResponse<Double>> getExpense() {
        return ResponseEntity.ok(ApiResponse.ok(dashboardService.getTotalExpense()));
    }

    /**
     * GET /api/summary/balance
     */
    @GetMapping("/balance")
    public ResponseEntity<ApiResponse<Double>> getBalance() {
        return ResponseEntity.ok(ApiResponse.ok(dashboardService.getNetBalance()));
    }
}
