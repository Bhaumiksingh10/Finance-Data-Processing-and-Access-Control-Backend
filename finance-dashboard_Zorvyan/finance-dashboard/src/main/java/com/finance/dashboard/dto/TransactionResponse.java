package com.finance.dashboard.dto;

import com.finance.dashboard.entity.Transaction;
import com.finance.dashboard.entity.TransactionType;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class TransactionResponse {
    private Long id;
    private Double amount;
    private TransactionType type;
    private String category;
    private LocalDate date;
    private String note;
    private String createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static TransactionResponse from(Transaction t) {
        TransactionResponse r = new TransactionResponse();
        r.setId(t.getId());
        r.setAmount(t.getAmount());
        r.setType(t.getType());
        r.setCategory(t.getCategory());
        r.setDate(t.getDate());
        r.setNote(t.getNote());
        r.setCreatedBy(t.getCreatedBy() != null ? t.getCreatedBy().getName() : null);
        r.setCreatedAt(t.getCreatedAt());
        r.setUpdatedAt(t.getUpdatedAt());
        return r;
    }
}
