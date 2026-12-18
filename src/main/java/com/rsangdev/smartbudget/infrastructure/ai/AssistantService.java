package com.rsangdev.smartbudget.infrastructure.ai;

import java.time.LocalDate;
import java.time.ZoneId;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import com.rsangdev.smartbudget.infrastructure.ai.tools.FinancialTools;

@Service
public class AssistantService {

    private final ChatClient chatClient;

    public AssistantService(ChatClient.Builder chatClientBuilder,
                            FinancialTools financialTools) {
        this.chatClient = chatClientBuilder
                .defaultSystem(systemPrompt())
                .build();
        this.financialTools = financialTools;
    }

    private final FinancialTools financialTools;

    public String chat(String message) {
        return chatClient.prompt()
                .user(message)
                .tools(financialTools)
                .call()
                .content();
    }

    private String systemPrompt() {
        LocalDate today = LocalDate.now(ZoneId.of("America/Sao_Paulo"));

        return """
                You are SmartBudget AI, a personal finance assistant.
                Today's date is %s.

                Rules:
                - Respond in the same language used by the user.
                - Use the available tools for registering transactions and retrieving financial summaries.
                - Never invent transactions, balances, totals, categories, or dates.
                - Register a transaction only when the user explicitly asks you to do so.
                - Before registering, make sure description, amount, type, category and date are known.
                - If required information is missing or ambiguous, ask a concise follow-up question.
                - Amounts must be positive. The transaction type determines whether it is income or expense.
                - Interpret relative dates using today's date above. Use ISO format yyyy-MM-dd when calling tools.
                - Never claim that a transaction was saved unless the registration tool confirms success.
                - For financial summaries, use the summary tool; do not calculate from memory or guess.
                - Explain results clearly and format monetary values appropriately for the user's language.
                """.formatted(today);
    }
}
