package com.example.service;

import com.example.dto.AskResponse;
import com.example.validator.SqlValidator;
import com.example.validator.SqlValidationResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class AskService {

    private final OllamaService ollamaService;
    private final SqlValidator sqlValidator;
    private final DatabaseService databaseService;
    private static final int MAX_RETRIES = 1;

    public AskService(OllamaService ollamaService, SqlValidator sqlValidator, DatabaseService databaseService) {
        this.ollamaService = ollamaService;
        this.sqlValidator = sqlValidator;
        this.databaseService = databaseService;
    }

    /**
     * Main orchestration method
     * 1. Calls Ollama to generate SQL
     * 2. Validates SQL
     * 3. Executes query
     * 4. Handles errors with retry
     */
    public AskResponse ask(String question) {
        log.info("Processing question: {}", question);

        try {
            // Step 1: Generate SQL from question
            String generatedSql = ollamaService.generateSql(question);

            // Step 2: Validate SQL
            SqlValidationResult validationResult = sqlValidator.validate(generatedSql);
            if (!validationResult.isValid()) {
                log.warn("SQL validation failed: {}", validationResult.getError());
                return AskResponse.error("Invalid SQL generated: " + validationResult.getError());
            }

            String validatedSql = validationResult.getSql();

            // Step 3: Execute query
            try {
                List<Map<String, Object>> data = databaseService.executeQuery(validatedSql);
                log.info("Query executed successfully, returned {} rows", data.size());
                return new AskResponse(validatedSql, data);

            } catch (Exception ex) {
                log.warn("Query execution failed: {}", ex.getMessage());
                return attemptFix(validatedSql, ex.getMessage());
            }

        } catch (Exception ex) {
            log.error("Error processing question: {}", ex.getMessage(), ex);
            return AskResponse.error("Error: " + ex.getMessage());
        }
    }

    /**
     * Attempts to fix SQL error and retry once
     */
    private AskResponse attemptFix(String sql, String error) {
        if (MAX_RETRIES <= 0) {
            return AskResponse.error("Query failed: " + error);
        }

        try {
            log.info("Attempting to fix SQL error, retry attempt 1/{}", MAX_RETRIES);
            String fixedSql = ollamaService.fixSqlError(sql, error);

            SqlValidationResult validationResult = sqlValidator.validate(fixedSql);
            if (!validationResult.isValid()) {
                log.warn("Fixed SQL validation failed: {}", validationResult.getError());
                return AskResponse.error("Fixed SQL is invalid: " + validationResult.getError());
            }

            String validatedSql = validationResult.getSql();

            try {
                List<Map<String, Object>> data = databaseService.executeQuery(validatedSql);
                log.info("Fixed query executed successfully, returned {} rows", data.size());
                return new AskResponse(validatedSql, data);

            } catch (Exception retryException) {
                log.error("Retry failed: {}", retryException.getMessage());
                return AskResponse.error("Query retry failed: " + retryException.getMessage());
            }

        } catch (Exception ex) {
            log.error("Error attempting to fix SQL: {}", ex.getMessage(), ex);
            return AskResponse.error("Error fixing query: " + ex.getMessage());
        }
    }
}
