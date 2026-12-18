package com.rsangdev.smartbudget.infrastructure.persistence;

import com.rsangdev.smartbudget.domain.model.Transaction;
import com.rsangdev.smartbudget.domain.enums.TransactionCategory;
import com.rsangdev.smartbudget.domain.enums.TransactionType;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface TransactionRepository
        extends JpaRepository<Transaction, UUID> {

    List<Transaction> findByType(TransactionType type);

    List<Transaction> findByCategory(TransactionCategory category);

    List<Transaction> findByDateBetween(
            LocalDate startDate,
            LocalDate endDate
    );

    List<Transaction> findAllByOrderByDateDesc();

    List<Transaction> findByTypeAndDateBetween(
            TransactionType type,
            LocalDate startDate,
            LocalDate endDate
    );
}
