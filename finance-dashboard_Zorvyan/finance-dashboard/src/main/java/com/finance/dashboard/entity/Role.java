package com.finance.dashboard.entity;

/**
 * Defines the three access levels in the system.
 * VIEWER  → read-only dashboard data
 * ANALYST → read records + access summaries/insights
 * ADMIN   → full management: users, records, everything
 */
public enum Role {
    VIEWER,
    ANALYST,
    ADMIN
}
