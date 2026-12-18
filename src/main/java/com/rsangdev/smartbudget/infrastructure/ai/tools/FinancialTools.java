package com.rsangdev.smartbudget.infrastructure.ai.tools;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import com.rsangdev.smartbudget.application.service.FinancialSummaryService;
import com.rsangdev.smartbudget.application.service.TransactionService;
import com.rsangdev.smartbudget.domain.enums.TransactionCategory;
import com.rsangdev.smartbudget.domain.enums.TransactionType;
import com.rsangdev.smartbudget.domain.model.Transaction;

@Component
public class FinancialTools {

    private final TransactionService transactionService;
    private final FinancialSummaryService summaryService;

    public FinancialTools(TransactionService transactionService,
                          FinancialSummaryService summaryService) {
        this.transactionService = transactionService;
        this.summaryService = summaryService;
    }

    @Tool(description = "Register a financial transaction after the user explicitly requests it. Required fields: description, positive amount, type (INCOME or EXPENSE), category and date in yyyy-MM-dd format.")
    public String registerTransaction(
            @ToolParam(description = "Short description of the transaction") String description,
            @ToolParam(description = "Positive monetary amount, for example 125.50") BigDecimal amount,
            @ToolParam(description = "INCOME or EXPENSE") String type,
            @ToolParam(description = "One of FOOD, TRANSPORT, HOUSING, HEALTH, ENTERTAINMENT, EDUCATION, OTHER") String category,
            @ToolParam(description = "Transaction date in yyyy-MM-dd format") String date) {

        try {
            TransactionType transactionType = TransactionType.valueOf(
                    type.trim().toUpperCase(Locale.ROOT));
            TransactionCategory transactionCategory = TransactionCategory.valueOf(
                    category.trim().toUpperCase(Locale.ROOT));
            LocalDate transactionDate = LocalDate.parse(date.trim());

            Transaction saved = transactionService.create(
                    description, amount, transactionType, transactionCategory, transactionDate);

            return "Transaction registered successfully. ID: " + saved.getId();
        } catch (IllegalArgumentException | DateTimeParseException exception) {
            return "Could not register transaction: check type, category and date. "
                    + exception.getMessage();
        }
    }

    @Tool(description = "Get the financial summary for a date range. Dates must use yyyy-MM-dd format.")
    public String getFinancialSummary(
            @ToolParam(description = "Start date in yyyy-MM-dd format") String startDate,
            @ToolParam(description = "End date in yyyy-MM-dd format") String endDate) {

        try {
            LocalDate start = LocalDate.parse(startDate.trim());
            LocalDate end = LocalDate.parse(endDate.trim());
            return summaryService.getSummary(start, end);
        } catch (DateTimeParseException exception) {
            return "Invalid date. Use yyyy-MM-dd format.";
        }
    }
}
