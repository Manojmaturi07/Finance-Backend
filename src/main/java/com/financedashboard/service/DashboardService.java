package com.financedashboard.service;

import com.financedashboard.config.CacheConfig;
import com.financedashboard.dto.CategoryTotalDto;
import com.financedashboard.dto.DashboardSummaryDto;
import com.financedashboard.dto.MonthlyTrendDto;
import com.financedashboard.exception.BadRequestException;
import com.financedashboard.model.TransactionType;
import com.financedashboard.repository.FinancialRecordRepository;
import com.financedashboard.repository.FinancialRecordRepository.CategoryTotalProjection;
import com.financedashboard.repository.FinancialRecordRepository.MonthlyTrendProjection;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService {

    private final FinancialRecordRepository financialRecordRepository;

    @Transactional(readOnly = true)
    @Cacheable(
            cacheNames = CacheConfig.DASHBOARD_CACHE,
            key =
                    "'summary:' + (#from == null ? 'null' : #from.toString()) + ':' + (#to == null ? 'null' : #to.toString())")
    public DashboardSummaryDto getSummary(LocalDate from, LocalDate to) {
        validateRange(from, to);
        BigDecimal income =
                financialRecordRepository.sumAmountByTypeFiltered(
                        TransactionType.INCOME, from, to);
        BigDecimal expense =
                financialRecordRepository.sumAmountByTypeFiltered(
                        TransactionType.EXPENSE, from, to);
        BigDecimal net = income.subtract(expense);
        return DashboardSummaryDto.builder()
                .totalIncome(income)
                .totalExpense(expense)
                .netBalance(net)
                .build();
    }

    @Transactional(readOnly = true)
    @Cacheable(
            cacheNames = CacheConfig.DASHBOARD_CACHE,
            key =
                    "'categories:' + (#from == null ? 'null' : #from.toString()) + ':' + (#to == null ? 'null' : #to.toString())")
    public List<CategoryTotalDto> getCategoryTotals(LocalDate from, LocalDate to) {
        validateRange(from, to);
        List<CategoryTotalProjection> rows =
                financialRecordRepository.sumAmountGroupByCategoryFiltered(from, to);
        return rows.stream()
                .map(
                        r ->
                                CategoryTotalDto.builder()
                                        .category(r.getCategory())
                                        .total(r.getTotal())
                                        .build())
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    @Cacheable(
            cacheNames = CacheConfig.DASHBOARD_CACHE,
            key = "'trends:' + #from.toString() + ':' + #to.toString()")
    public List<MonthlyTrendDto> getMonthlyTrends(LocalDate from, LocalDate to) {
        validateRange(from, to);
        if (from == null || to == null) {
            throw new BadRequestException("Monthly trends require both 'from' and 'to' dates");
        }
        List<MonthlyTrendProjection> rows =
                financialRecordRepository.monthlyTrendsBetween(from, to);
        return rows.stream()
                .map(
                        r -> {
                            BigDecimal income = defaultZero(r.getIncome());
                            BigDecimal expense = defaultZero(r.getExpense());
                            return MonthlyTrendDto.builder()
                                    .year(r.getYear())
                                    .month(r.getMonth())
                                    .income(income)
                                    .expense(expense)
                                    .net(income.subtract(expense))
                                    .build();
                        })
                .collect(Collectors.toList());
    }

    private static BigDecimal defaultZero(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    private void validateRange(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            log.warn("Invalid dashboard date range: from={} after to={}", from, to);
            throw new BadRequestException("'from' date must be on or before 'to' date");
        }
    }
}
