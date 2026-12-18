package com.rsangdev.smartbudget.application.service;

import com.rsangdev.smartbudget.domain.enums.TransactionCategory;
import com.rsangdev.smartbudget.domain.enums.TransactionType;
import com.rsangdev.smartbudget.domain.model.Transaction;
import com.rsangdev.smartbudget.infrastructure.persistence.TransactionRepository;
import com.rsangdev.smartbudget.presentation.exception.ResourceNotFoundException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository repository;

    @InjectMocks
    private TransactionService service;

    @Test
    void shouldCreateTransaction() {

        when(repository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Transaction result = service.create(
                "Supermarket",
                new BigDecimal("150.00"),
                TransactionType.EXPENSE,
                TransactionCategory.FOOD,
                LocalDate.now()
        );

        assertEquals("Supermarket", result.getDescription());
        assertEquals(0, new BigDecimal("150.00")
                .compareTo(result.getAmount()));

        verify(repository).save(any(Transaction.class));
    }

    @Test
    void shouldRejectNegativeAmount() {

        assertThrows(IllegalArgumentException.class, () ->
                service.create(
                    "Supermarket",
                    new BigDecimal("-150.00"),
                    TransactionType.EXPENSE,
                    TransactionCategory.FOOD,
                    LocalDate.now()
                )
        );

        verify(repository, never()).save(any());
    }

    @Test
    void shouldThrowWhenTransactionDoesNotExist() {

        UUID id = UUID.randomUUID();

        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                service.findById(id)
        );
    }
}
