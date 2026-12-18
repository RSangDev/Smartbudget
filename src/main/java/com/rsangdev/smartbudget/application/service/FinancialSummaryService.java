package com.rsangdev.smartbudget.application.service;

import com.rsangdev.smartbudget.domain.model.Transaction;
import com.rsangdev.smartbudget.infrastructure.persistence.TransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class FinancialSummaryService {

    private final TransactionRepository repository;

    public FinancialSummaryService(TransactionRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public String getSummary(LocalDate startDate, LocalDate endDate) {

        if (startDate == null || endDate == null
                || startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Invalid date range");
        }

        var transactions = repository.findByDateBetween(startDate, endDate);

        BigDecimal income = transactions.stream()
                .filter(t -> t.getType().name().equals("INCOME"))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal expenses = transactions.stream()
                .filter(t -> t.getType().name().equals("EXPENSE"))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, BigDecimal> expensesByCategory = transactions.stream()
                .filter(t -> t.getType().name().equals("EXPENSE"))
                .collect(Collectors.groupingBy(
                    t -> t.getCategory().name(),
                    Collectors.reducing(
                        BigDecimal.ZERO,
                        Transaction::getAmount,
                        BigDecimal::add
                    )
                ));

        BigDecimal balance = income.subtract(expenses);

        return """
            Financial summary
            Period: %s to %s
            Total income: R$ %s
            Total expenses: R$ %s
            Balance: R$ %s
            Expenses by category: %s
            """.formatted(
                startDate,
                endDate,
                income,
                expenses,
                balance,
                expensesByCategory
            );
    }
}
