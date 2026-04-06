package com.finance.dashboard.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class SummaryResponse {
    private Double totalIncome;
    private Double totalExpense;
    private Double netBalance;
    private Map<String, Double> incomeByCategory;
    private Map<String, Double> expenseByCategory;
    private List<MonthlyTrend> monthlyTrends;
    private List<RecentActivity> recentActivity;

    @Data
    public static class MonthlyTrend {
        private int year;
        private int month;
        private String monthName;
        private Double income;
        private Double expense;
        private Double net;
    }

    @Data
    public static class RecentActivity {
        private Long id;
        private Double amount;
        private String type;
        private String category;
        private String date;
        private String note;
    }
}
