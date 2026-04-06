package com.finance.dashboard.service;

import com.finance.dashboard.dto.SummaryResponse;
import com.finance.dashboard.entity.Transaction;
import com.finance.dashboard.entity.TransactionType;
import com.finance.dashboard.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Month;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    @Autowired
    private TransactionRepository transactionRepository;

    /**
     * Full dashboard summary in a single call.
     * Includes totals, per-category breakdown, monthly trends (last 6 months),
     * and recent activity (last 10 transactions).
     */
    public SummaryResponse getSummary() {
        SummaryResponse summary = new SummaryResponse();

        // Total income and expense
        double totalIncome = transactionRepository.sumByType(TransactionType.INCOME);
        double totalExpense = transactionRepository.sumByType(TransactionType.EXPENSE);

        summary.setTotalIncome(totalIncome);
        summary.setTotalExpense(totalExpense);
        summary.setNetBalance(totalIncome - totalExpense);

        // Category breakdown
        summary.setIncomeByCategory(buildCategoryMap(TransactionType.INCOME));
        summary.setExpenseByCategory(buildCategoryMap(TransactionType.EXPENSE));

        // Monthly trends for the last 6 months
        LocalDate sixMonthsAgo = LocalDate.now().minusMonths(6).withDayOfMonth(1);
        summary.setMonthlyTrends(buildMonthlyTrends(sixMonthsAgo));

        // Recent activity (last 10)
        summary.setRecentActivity(buildRecentActivity());

        return summary;
    }

    // --- Individual endpoints (also useful if frontend needs just one figure) ---

    public double getTotalIncome() {
        return transactionRepository.sumByType(TransactionType.INCOME);
    }

    public double getTotalExpense() {
        return transactionRepository.sumByType(TransactionType.EXPENSE);
    }

    public double getNetBalance() {
        return getTotalIncome() - getTotalExpense();
    }

    // --- Private helpers ---

    private Map<String, Double> buildCategoryMap(TransactionType type) {
        List<Object[]> rows = transactionRepository.sumGroupedByCategory(type);
        Map<String, Double> map = new LinkedHashMap<>();
        for (Object[] row : rows) {
            map.put((String) row[0], ((Number) row[1]).doubleValue());
        }
        return map;
    }

    private List<SummaryResponse.MonthlyTrend> buildMonthlyTrends(LocalDate from) {
        List<Object[]> rows = transactionRepository.monthlyTrend(from);

        // Merge INCOME and EXPENSE rows for the same year+month into one trend object
        Map<String, SummaryResponse.MonthlyTrend> trendMap = new LinkedHashMap<>();

        for (Object[] row : rows) {
            int year = ((Number) row[0]).intValue();
            int month = ((Number) row[1]).intValue();
            TransactionType type = TransactionType.valueOf(row[2].toString());
            double amount = ((Number) row[3]).doubleValue();

            String key = year + "-" + String.format("%02d", month);
            SummaryResponse.MonthlyTrend trend = trendMap.computeIfAbsent(key, k -> {
                SummaryResponse.MonthlyTrend t = new SummaryResponse.MonthlyTrend();
                t.setYear(year);
                t.setMonth(month);
                t.setMonthName(Month.of(month).name());
                t.setIncome(0.0);
                t.setExpense(0.0);
                return t;
            });

            if (type == TransactionType.INCOME) {
                trend.setIncome(amount);
            } else {
                trend.setExpense(amount);
            }
            trend.setNet(trend.getIncome() - trend.getExpense());
        }

        return new ArrayList<>(trendMap.values());
    }

    private List<SummaryResponse.RecentActivity> buildRecentActivity() {
        List<Transaction> recent = transactionRepository.findRecentActivity(
                PageRequest.of(0, 10));

        return recent.stream().map(t -> {
            SummaryResponse.RecentActivity activity = new SummaryResponse.RecentActivity();
            activity.setId(t.getId());
            activity.setAmount(t.getAmount());
            activity.setType(t.getType().name());
            activity.setCategory(t.getCategory());
            activity.setDate(t.getDate().toString());
            activity.setNote(t.getNote());
            return activity;
        }).collect(Collectors.toList());
    }
}
