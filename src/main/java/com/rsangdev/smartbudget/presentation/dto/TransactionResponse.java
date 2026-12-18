package com.rsangdev.smartbudget.presentation.dto;


import com.rsangdev.smartbudget.domain.enums.TransactionCategory;
import com.rsangdev.smartbudget.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record TransactionResponse(
    UUID id,
    String description,
    BigDecimal amount,
    TransactionType type,
    TransactionCategory category,
    LocalDate date,
    LocalDateTime createdAt
) {}
