package com.example.validator;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SqlValidator {

    private static final String[] UNSAFE_KEYWORDS = {"DELETE", "UPDATE", "INSERT", "DROP", "ALTER", "TRUNCATE", "CREATE", "REPLACE"};
    private static final String[] SAFE_PREFIXES = {"SELECT", "WITH"};

    /**
     * Validates and sanitizes SQL query
     * - Ensures it's a SELECT query
     * - Blocks unsafe keywords
     * - Adds LIMIT 100 if missing
     */
    public SqlValidationResult validate(String sql) {
        if (sql == null || sql.trim().isEmpty()) {
            return SqlValidationResult.error("Query cannot be empty");
        }

        String trimmedSql = sql.trim();

        // Check if query starts with SELECT or WITH (CTE)
        boolean isSafePrefix = false;
        for (String prefix : SAFE_PREFIXES) {
            if (trimmedSql.toUpperCase().startsWith(prefix)) {
                isSafePrefix = true;
                break;
            }
        }

        if (!isSafePrefix) {
            log.warn("Query does not start with safe prefix: {}", trimmedSql);
            return SqlValidationResult.error("Query must be a SELECT statement");
        }

        // Check for unsafe keywords
        String upperSql = trimmedSql.toUpperCase();
        for (String keyword : UNSAFE_KEYWORDS) {
            if (upperSql.contains(" " + keyword + " ") || upperSql.contains(" " + keyword + ";")) {
                log.warn("Unsafe keyword detected: {}", keyword);
                return SqlValidationResult.error("Unsafe SQL keywords detected: " + keyword);
            }
        }

        // Add LIMIT if missing
        if (!upperSql.contains("LIMIT")) {
            trimmedSql = trimmedSql.replaceAll(";\\s*$", "") + " LIMIT 100";
            if (!trimmedSql.endsWith(";")) {
                trimmedSql += ";";
            }
        }

        log.info("Query validation passed: {}", trimmedSql);
        return SqlValidationResult.success(trimmedSql);
    }
}
