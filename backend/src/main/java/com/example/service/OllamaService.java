package com.example.service;

import com.example.config.OllamaProperties;
import com.example.dto.ollama.OllamaRequest;
import com.example.dto.ollama.OllamaResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Slf4j
@Service
public class OllamaService {

    private final WebClient webClient;
    private final OllamaProperties ollamaProperties;

    public OllamaService(WebClient webClient, OllamaProperties ollamaProperties) {
        this.webClient = webClient;
        this.ollamaProperties = ollamaProperties;
    }

    /**
     * Calls Ollama API to generate SQL from natural language
     */
    public String generateSql(String question) {
        String prompt = buildPrompt(question);
        log.info("Calling Ollama with question: {}", question);

        try {
            OllamaRequest request = new OllamaRequest(ollamaProperties.getModel(), prompt, false);

            OllamaResponse response = webClient.post()
                    .uri("/api/generate")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(OllamaResponse.class)
                    .timeout(Duration.ofSeconds(120))
                    .onErrorMap(ex -> {
                        log.error("Ollama API error: {}", ex.getMessage());
                        return new RuntimeException("Failed to call Ollama API: " + ex.getMessage(), ex);
                    })
                    .block();

            if (response != null && response.getResponse() != null) {
                String sql = extractSql(response.getResponse());
                log.info("Generated SQL: {}", sql);
                return sql;
            }

            throw new RuntimeException("Empty response from Ollama");

        } catch (WebClientResponseException ex) {
            log.error("WebClient error: {} - {}", ex.getStatusCode(), ex.getResponseBodyAsString());
            throw new RuntimeException("Ollama API error: " + ex.getStatusCode(), ex);
        } catch (Exception ex) {
            log.error("Unexpected error calling Ollama: {}", ex.getMessage(), ex);
            throw new RuntimeException("Failed to generate SQL: " + ex.getMessage(), ex);
        }
    }

    /**
     * Calls Ollama API to fix SQL errors
     */
    public String fixSqlError(String sql, String error) {
        String prompt = buildFixPrompt(sql, error);
        log.info("Attempting to fix SQL error: {}", error);

        try {
            OllamaRequest request = new OllamaRequest(ollamaProperties.getModel(), prompt, false);

            OllamaResponse response = webClient.post()
                    .uri("/api/generate")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(OllamaResponse.class)
                    .timeout(Duration.ofSeconds(120))
                    .block();

            if (response != null && response.getResponse() != null) {
                String fixedSql = extractSql(response.getResponse());
                log.info("Fixed SQL: {}", fixedSql);
                return fixedSql;
            }

            throw new RuntimeException("Empty response from Ollama");

        } catch (Exception ex) {
            log.error("Failed to fix SQL: {}", ex.getMessage(), ex);
            throw new RuntimeException("Failed to fix SQL error: " + ex.getMessage(), ex);
        }
    }

    private String buildPrompt(String question) {
        return """
                You are a SQL generator.

                Database schema:
                users(id, email, phone, first_name, last_name, password_hash, global_role, email_verified_at, phone_verified_at, last_login_at, status, deleted_at, created_at, updated_at)
                orders(id, order_number, tenant_id, store_id, user_id, address_id, subtotal, discount, tax, delivery_fee, total_amount, status, payment_method, payment_status, coupon_code, notes, estimated_delivered_at, delivered_at, deleted_at, created_at, updated_at)

                Rules:
                - Only generate SELECT queries
                - Do not generate DELETE, UPDATE, INSERT, DROP
                - No explanation
                - No markdown
                - Always include LIMIT 100
                - Return only the SQL query, nothing else

                Examples:
                Q: How many users are there
                SQL: SELECT COUNT(*) as total_users FROM users LIMIT 100;

                Q: Get all users
                SQL: SELECT * FROM users LIMIT 100;

                Q: Users created today
                SQL: SELECT * FROM users WHERE DATE(created_at)=CURRENT_DATE LIMIT 100;

                Q: Get active users
                SQL: SELECT * FROM users WHERE status='ACTIVE' LIMIT 100;

                Q: Get all orders
                SQL: SELECT * FROM orders LIMIT 100;

                Q: How many orders are there
                SQL: SELECT COUNT(*) as total_orders FROM orders LIMIT 100;

                Q: Get orders with their user details
                SQL: SELECT o.*, u.email, u.first_name, u.last_name FROM orders o JOIN users u ON o.user_id = u.id LIMIT 100;

                Q: Get today's orders
                SQL: SELECT * FROM orders WHERE DATE(created_at)=CURRENT_DATE LIMIT 100;

                Q: Get pending orders
                SQL: SELECT * FROM orders WHERE status='PENDING' LIMIT 100;

                User Question:
                """ + question;
    }

    private String buildFixPrompt(String sql, String error) {
        return """
                You are a SQL generator and debugger.

                Database schema:
                users(id, email, phone, first_name, last_name, password_hash, global_role, email_verified_at, phone_verified_at, last_login_at, status, deleted_at, created_at, updated_at)
                orders(id, order_number, tenant_id, store_id, user_id, address_id, subtotal, discount, tax, delivery_fee, total_amount, status, payment_method, payment_status, coupon_code, notes, estimated_delivered_at, delivered_at, deleted_at, created_at, updated_at)

                Fix this SQL error:
                SQL: """ + sql + """

                Error: """ + error + """

                Rules:
                - Only generate SELECT queries
                - Always include LIMIT 100
                - No explanation
                - No markdown
                - Return only the corrected SQL query
                """;
    }

    /**
     * Extracts SQL from the response (removes markdown code blocks and "SQL:" prefix if present)
     */
    private String extractSql(String response) {
        String trimmed = response.trim();

        // Remove "SQL:" prefix if present
        if (trimmed.toUpperCase().startsWith("SQL:")) {
            trimmed = trimmed.substring(4).trim();
        }

        // Remove markdown code block if present
        if (trimmed.contains("```sql")) {
            trimmed = trimmed.substring(trimmed.indexOf("```sql") + 6);
            trimmed = trimmed.substring(0, trimmed.indexOf("```"));
        } else if (trimmed.contains("```")) {
            trimmed = trimmed.substring(trimmed.indexOf("```") + 3);
            trimmed = trimmed.substring(0, trimmed.indexOf("```"));
        }

        return trimmed.trim();
    }
}
