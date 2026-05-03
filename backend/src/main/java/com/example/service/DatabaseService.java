package com.example.service;

import com.example.config.QueryProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class DatabaseService {

    private final JdbcTemplate jdbcTemplate;
    private final QueryProperties queryProperties;

    public DatabaseService(JdbcTemplate jdbcTemplate, QueryProperties queryProperties) {
        this.jdbcTemplate = jdbcTemplate;
        this.queryProperties = queryProperties;
    }

    /**
     * Executes a SELECT query with timeout protection
     */
    public List<Map<String, Object>> executeQuery(String sql) {
        log.info("Executing query: {}", sql);

        // Set query timeout
        jdbcTemplate.setQueryTimeout(queryProperties.getTimeoutSeconds());

        try {
            return jdbcTemplate.query(sql, (rs, rowNum) -> {
                Map<String, Object> row = new java.util.LinkedHashMap<>();
                for (int i = 1; i <= rs.getMetaData().getColumnCount(); i++) {
                    row.put(rs.getMetaData().getColumnName(i), rs.getObject(i));
                }
                return row;
            });

        } catch (org.springframework.dao.DataAccessException ex) {
            log.error("Query execution timeout or error: {}", ex.getMessage());
            throw new RuntimeException("Query execution failed: " + ex.getMessage(), ex);
        } catch (Exception ex) {
            log.error("Query execution error: {}", ex.getMessage(), ex);
            throw new RuntimeException("Query execution failed: " + ex.getMessage(), ex);
        }
    }
}
