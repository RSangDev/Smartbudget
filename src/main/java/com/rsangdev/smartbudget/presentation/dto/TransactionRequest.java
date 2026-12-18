package com.rsangdev.smartbudget.presentation.dto;

import com.rsangdev.smartbudget.domain.enums.TransactionCategory;
import com.rsangdev.smartbudget.domain.enums.TransactionType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionRequest(

    @NotBlank
    @Size(max = 150)
    String description,

    @NotNull
    @DecimalMin(value = "0.01")
    @Digits(integer = 10, fraction = 2)
    BigDecimal amount,

    @NotNull
    TransactionType type,

    @NotNull
    TransactionCategory category,

    @NotNull
    LocalDate date

) {}
