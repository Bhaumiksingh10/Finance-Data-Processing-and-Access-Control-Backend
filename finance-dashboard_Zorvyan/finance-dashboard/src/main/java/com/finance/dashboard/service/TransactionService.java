package com.finance.dashboard.service;

import com.finance.dashboard.dto.TransactionRequest;
import com.finance.dashboard.dto.TransactionResponse;
import com.finance.dashboard.entity.Transaction;
import com.finance.dashboard.entity.TransactionType;
import com.finance.dashboard.entity.User;
import com.finance.dashboard.exception.AppExceptions;
import com.finance.dashboard.repository.TransactionRepository;
import com.finance.dashboard.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class TransactionService {

    @Autowired private TransactionRepository transactionRepository;
    @Autowired private UserRepository userRepository;

    /**
     * Create a new transaction. Requires the email of the authenticated user
     * so it can be linked as the creator.
     */
    @Transactional
    public TransactionResponse create(TransactionRequest request, String creatorEmail) {
        User creator = userRepository.findByEmail(creatorEmail)
                .orElseThrow(() -> new AppExceptions.ResourceNotFoundException(
                        "User not found: " + creatorEmail));

        Transaction transaction = Transaction.builder()
                .amount(request.getAmount())
                .type(request.getType())
                .category(request.getCategory())
                .date(request.getDate())
                .note(request.getNote())
                .createdBy(creator)
                .deleted(false)
                .build();

        return TransactionResponse.from(transactionRepository.save(transaction));
    }

    /**
     * Paginated list with optional filters.
     * All filters are optional — passing null means "no filter on that field".
     */
    public Page<TransactionResponse> getAll(
            TransactionType type,
            String category,
            LocalDate from,
            LocalDate to,
            int page,
            int size,
            String sortBy,
            String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        return transactionRepository
                .findAllFiltered(type, category, from, to, pageable)
                .map(TransactionResponse::from);
    }

    public TransactionResponse getById(Long id) {
        Transaction t = findActiveOrThrow(id);
        return TransactionResponse.from(t);
    }

    @Transactional
    public TransactionResponse update(Long id, TransactionRequest request) {
        Transaction t = findActiveOrThrow(id);

        t.setAmount(request.getAmount());
        t.setType(request.getType());
        t.setCategory(request.getCategory());
        t.setDate(request.getDate());
        t.setNote(request.getNote());

        return TransactionResponse.from(transactionRepository.save(t));
    }

    /**
     * Soft delete — marks the record as deleted rather than removing it.
     * This preserves audit history and allows recovery if needed.
     */
    @Transactional
    public void delete(Long id) {
        Transaction t = findActiveOrThrow(id);
        t.setDeleted(true);
        transactionRepository.save(t);
    }

    private Transaction findActiveOrThrow(Long id) {
        return transactionRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new AppExceptions.ResourceNotFoundException("Transaction", id));
    }
}
