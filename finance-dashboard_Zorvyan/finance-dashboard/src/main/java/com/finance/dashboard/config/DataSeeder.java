package com.finance.dashboard.config;

import com.finance.dashboard.entity.*;
import com.finance.dashboard.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Seeds the database with demo data on every startup (H2 drops and recreates tables).
 * This makes it immediately testable without needing to run Postman setup calls first.
 *
 * Seeded credentials:
 *   admin@finance.com  / admin123   → ADMIN
 *   analyst@finance.com / analyst123 → ANALYST
 *   viewer@finance.com  / viewer123  → VIEWER
 */
@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired private UserRepository userRepository;
    @Autowired private TransactionRepository transactionRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) return; // already seeded

        // --- Users ---
        User admin = userRepository.save(User.builder()
                .name("Admin User")
                .email("admin@finance.com")
                .password(passwordEncoder.encode("admin123"))
                .role(Role.ADMIN)
                .active(true)
                .build());

        User analyst = userRepository.save(User.builder()
                .name("Analyst User")
                .email("analyst@finance.com")
                .password(passwordEncoder.encode("analyst123"))
                .role(Role.ANALYST)
                .active(true)
                .build());

        userRepository.save(User.builder()
                .name("Viewer User")
                .email("viewer@finance.com")
                .password(passwordEncoder.encode("viewer123"))
                .role(Role.VIEWER)
                .active(true)
                .build());

        // --- Transactions ---
        List<Transaction> transactions = List.of(
            makeTransaction(5000.0, TransactionType.INCOME,  "Salary",      LocalDate.now().minusDays(30), "Monthly salary",        admin),
            makeTransaction(1200.0, TransactionType.INCOME,  "Freelance",   LocalDate.now().minusDays(25), "Web project",           admin),
            makeTransaction( 450.0, TransactionType.EXPENSE, "Rent",        LocalDate.now().minusDays(28), "Monthly rent",          analyst),
            makeTransaction( 120.0, TransactionType.EXPENSE, "Groceries",   LocalDate.now().minusDays(20), "Weekly groceries",      analyst),
            makeTransaction( 200.0, TransactionType.EXPENSE, "Utilities",   LocalDate.now().minusDays(15), "Electricity + water",   analyst),
            makeTransaction(4800.0, TransactionType.INCOME,  "Salary",      LocalDate.now().minusDays(60), "Previous month salary", admin),
            makeTransaction( 350.0, TransactionType.EXPENSE, "Transport",   LocalDate.now().minusDays(10), "Fuel and metro",        analyst),
            makeTransaction( 800.0, TransactionType.INCOME,  "Freelance",   LocalDate.now().minusDays(5),  "Design work",           admin),
            makeTransaction(  80.0, TransactionType.EXPENSE, "Groceries",   LocalDate.now().minusDays(3),  "Mid-week shopping",     analyst),
            makeTransaction( 600.0, TransactionType.EXPENSE, "Dining",      LocalDate.now().minusDays(1),  "Team dinner",           analyst)
        );

        transactionRepository.saveAll(transactions);

        System.out.println("=================================================");
        System.out.println("  Demo data seeded. Login credentials:");
        System.out.println("  admin@finance.com   / admin123    (ADMIN)");
        System.out.println("  analyst@finance.com / analyst123  (ANALYST)");
        System.out.println("  viewer@finance.com  / viewer123   (VIEWER)");
        System.out.println("=================================================");
    }

    private Transaction makeTransaction(Double amount, TransactionType type,
                                        String category, LocalDate date,
                                        String note, User creator) {
        return Transaction.builder()
                .amount(amount)
                .type(type)
                .category(category)
                .date(date)
                .note(note)
                .createdBy(creator)
                .deleted(false)
                .build();
    }
}
