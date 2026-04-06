package com.finance.dashboard;

import com.finance.dashboard.dto.TransactionRequest;
import com.finance.dashboard.dto.TransactionResponse;
import com.finance.dashboard.entity.*;
import com.finance.dashboard.exception.AppExceptions;
import com.finance.dashboard.repository.TransactionRepository;
import com.finance.dashboard.repository.UserRepository;
import com.finance.dashboard.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock private TransactionRepository transactionRepository;
    @Mock private UserRepository userRepository;
    @InjectMocks private TransactionService transactionService;

    private User testUser;
    private Transaction testTransaction;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .name("Test User")
                .email("test@finance.com")
                .role(Role.ANALYST)
                .active(true)
                .build();

        testTransaction = Transaction.builder()
                .id(1L)
                .amount(1000.0)
                .type(TransactionType.INCOME)
                .category("Salary")
                .date(LocalDate.now())
                .note("Monthly salary")
                .createdBy(testUser)
                .deleted(false)
                .build();
    }

    @Test
    void createTransaction_success() {
        TransactionRequest request = new TransactionRequest();
        request.setAmount(1000.0);
        request.setType(TransactionType.INCOME);
        request.setCategory("Salary");
        request.setDate(LocalDate.now());

        when(userRepository.findByEmail("test@finance.com")).thenReturn(Optional.of(testUser));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(testTransaction);

        TransactionResponse response = transactionService.create(request, "test@finance.com");

        assertThat(response).isNotNull();
        assertThat(response.getAmount()).isEqualTo(1000.0);
        assertThat(response.getType()).isEqualTo(TransactionType.INCOME);
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void createTransaction_userNotFound_throwsException() {
        TransactionRequest request = new TransactionRequest();
        request.setAmount(500.0);
        request.setType(TransactionType.EXPENSE);
        request.setCategory("Food");
        request.setDate(LocalDate.now());

        when(userRepository.findByEmail("ghost@finance.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionService.create(request, "ghost@finance.com"))
                .isInstanceOf(AppExceptions.ResourceNotFoundException.class)
                .hasMessageContaining("ghost@finance.com");
    }

    @Test
    void getById_existingTransaction_returnsResponse() {
        when(transactionRepository.findByIdAndDeletedFalse(1L))
                .thenReturn(Optional.of(testTransaction));

        TransactionResponse response = transactionService.getById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getCategory()).isEqualTo("Salary");
    }

    @Test
    void getById_notFound_throwsException() {
        when(transactionRepository.findByIdAndDeletedFalse(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionService.getById(99L))
                .isInstanceOf(AppExceptions.ResourceNotFoundException.class);
    }

    @Test
    void delete_softDeletesTransaction() {
        when(transactionRepository.findByIdAndDeletedFalse(1L))
                .thenReturn(Optional.of(testTransaction));
        when(transactionRepository.save(any())).thenReturn(testTransaction);

        transactionService.delete(1L);

        // Verify the transaction was marked deleted, not removed
        assertThat(testTransaction.isDeleted()).isTrue();
        verify(transactionRepository, times(1)).save(testTransaction);
        verify(transactionRepository, never()).deleteById(any());
    }

    @Test
    void update_existingTransaction_updatesFields() {
        TransactionRequest updateRequest = new TransactionRequest();
        updateRequest.setAmount(2000.0);
        updateRequest.setType(TransactionType.INCOME);
        updateRequest.setCategory("Bonus");
        updateRequest.setDate(LocalDate.now());
        updateRequest.setNote("Year-end bonus");

        Transaction updated = Transaction.builder()
                .id(1L)
                .amount(2000.0)
                .type(TransactionType.INCOME)
                .category("Bonus")
                .date(LocalDate.now())
                .note("Year-end bonus")
                .createdBy(testUser)
                .deleted(false)
                .build();

        when(transactionRepository.findByIdAndDeletedFalse(1L))
                .thenReturn(Optional.of(testTransaction));
        when(transactionRepository.save(any())).thenReturn(updated);

        TransactionResponse response = transactionService.update(1L, updateRequest);

        assertThat(response.getAmount()).isEqualTo(2000.0);
        assertThat(response.getCategory()).isEqualTo("Bonus");
    }
}
