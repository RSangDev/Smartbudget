package com.rsangdev.smartbudget.presentation.controller;

import com.rsangdev.smartbudget.application.service.TransactionService;
import com.rsangdev.smartbudget.domain.model.Transaction;
import com.rsangdev.smartbudget.presentation.dto.TransactionRequest;
import com.rsangdev.smartbudget.presentation.dto.TransactionResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse create(
            @Valid @RequestBody TransactionRequest request) {

        Transaction transaction = service.create(
            request.description(),
            request.amount(),
            request.type(),
            request.category(),
            request.date()
        );

        return toResponse(transaction);
    }

    @GetMapping
    public List<TransactionResponse> findAll() {
        return service.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public TransactionResponse findById(@PathVariable UUID id) {
        return toResponse(service.findById(id));
    }

    @PutMapping("/{id}")
    public TransactionResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody TransactionRequest request) {

        Transaction transaction = service.update(
            id,
            request.description(),
            request.amount(),
            request.type(),
            request.category(),
            request.date()
        );

        return toResponse(transaction);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }

    private TransactionResponse toResponse(Transaction transaction) {
        return new TransactionResponse(
            transaction.getId(),
            transaction.getDescription(),
            transaction.getAmount(),
            transaction.getType(),
            transaction.getCategory(),
            transaction.getDate(),
            transaction.getCreatedAt()
        );
    }
}
