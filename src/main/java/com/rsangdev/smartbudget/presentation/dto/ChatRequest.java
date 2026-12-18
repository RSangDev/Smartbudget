package com.rsangdev.smartbudget.presentation.dto;

import jakarta.validation.constraints.NotBlank;

public record ChatRequest(
    @NotBlank String message
) {}
