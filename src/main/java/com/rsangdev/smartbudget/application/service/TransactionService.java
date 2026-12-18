package com.rsangdev.smartbudget.application.service;


import com.rsangdev.smartbudget.domain.enums.TransactionCategory;
import com.rsangdev.smartbudget.domain.enums.TransactionType;
import com.rsangdev.smartbudget.domain.model.Transaction;
import com.rsangdev.smartbudget.infrastructure.persistence.TransactionRepository;
import com.rsangdev.smartbudget.presentation.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;



@Service
@Transactional
public class TransactionService {

    private final TransactionRepository repository;

    public TransactionService(TransactionRepository repository) {
        this.repository = repository;
    }

    public Transaction create(
            String description,
            BigDecimal amount,
            TransactionType type,
            TransactionCategory category,
            LocalDate date
    ) {
        validateTransaction(description, amount, type, category, date);

        Transaction transaction = new Transaction(
                description,
                amount,
                type,
                category,
                date
        );

        return repository.save(transaction);
    }

    @Transactional(readOnly = true)
    public Transaction findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Transaction not found: " + id
                        )
                );
    }

    @Transactional(readOnly = true)
    public List<Transaction> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Transaction> findByType(TransactionType type) {
        return repository.findByType(type);
    }

    @Transactional(readOnly = true)
    public List<Transaction> findByCategory(
            TransactionCategory category
    ) {
        return repository.findByCategory(category);
    }

    @Transactional(readOnly = true)
    public List<Transaction> findByPeriod(
            LocalDate startDate,
            LocalDate endDate
    ) {
        if (startDate == null || endDate == null ||
                startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Invalid date range");
        }

        return repository.findByDateBetween(startDate, endDate);
    }

    public Transaction update(
            UUID id,
            String description,
            BigDecimal amount,
            TransactionType type,
            TransactionCategory category,
            LocalDate date
    ) {
        validateTransaction(description, amount, type, category, date);

        Transaction transaction = findById(id);

        transaction.setDescription(description);
        transaction.setAmount(amount);
        transaction.setType(type);
        transaction.setCategory(category);
        transaction.setDate(date);

        return repository.save(transaction);
    }

    public void delete(UUID id) {
        Transaction transaction = findById(id);
        repository.delete(transaction);
    }

    private void validateTransaction(
            String description,
            BigDecimal amount,
            TransactionType type,
            TransactionCategory category,
            LocalDate date
    ) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                    "Description cannot be empty"
            );
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero"
            );
        }

        if (type == null || category == null || date == null) {
            throw new IllegalArgumentException(
                    "Transaction fields cannot be null"
            );
        }
    }
}
