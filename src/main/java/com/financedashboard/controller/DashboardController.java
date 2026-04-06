package com.financedashboard.controller;

import com.financedashboard.dto.CategoryTotalDto;
import com.financedashboard.dto.DashboardSummaryDto;
import com.financedashboard.dto.FinancialRecordResponseDto;
import com.financedashboard.dto.MonthlyTrendDto;
import com.financedashboard.service.DashboardService;
import com.financedashboard.service.FinancialRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Analytics (ANALYST+) and recent activity (VIEWER+); summary/category/trends are cached briefly")
@SecurityRequirement(name = "bearerAuth")
public class DashboardController {

    private final DashboardService dashboardService;
    private final FinancialRecordService financialRecordService;

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    @Operation(summary = "Total income, total expenses, net balance (optional date range)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Summary totals"),
        @ApiResponse(responseCode = "403", description = "VIEWER cannot access aggregate endpoints")
    })
    public ResponseEntity<DashboardSummaryDto> summary(
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to) {
        return ResponseEntity.ok(dashboardService.getSummary(from, to));
    }

    @GetMapping("/category-totals")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    @Operation(summary = "Totals grouped by category (optional date range)")
    public ResponseEntity<List<CategoryTotalDto>> categoryTotals(
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to) {
        return ResponseEntity.ok(dashboardService.getCategoryTotals(from, to));
    }

    @GetMapping("/monthly-trends")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    @Operation(summary = "Income/expense/net per month (requires from and to)")
    public ResponseEntity<List<MonthlyTrendDto>> monthlyTrends(
            @RequestParam @Parameter(description = "Range start (inclusive)") LocalDate from,
            @RequestParam @Parameter(description = "Range end (inclusive)") LocalDate to) {
        return ResponseEntity.ok(dashboardService.getMonthlyTrends(from, to));
    }

    @GetMapping("/recent-transactions")
    @PreAuthorize("hasAnyRole('VIEWER', 'ANALYST', 'ADMIN')")
    @Operation(summary = "Most recent transactions (read-only)")
    public ResponseEntity<List<FinancialRecordResponseDto>> recent(
            @RequestParam(defaultValue = "10")
                    @Parameter(description = "Max items (1–100)")
                    int limit) {
        return ResponseEntity.ok(financialRecordService.findRecent(limit));
    }
}
