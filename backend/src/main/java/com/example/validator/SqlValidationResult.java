package com.example.validator;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SqlValidationResult {
    private boolean valid;
    private String sql;
    private String error;

    public static SqlValidationResult success(String sql) {
        return new SqlValidationResult(true, sql, null);
    }

    public static SqlValidationResult error(String error) {
        return new SqlValidationResult(false, null, error);
    }
}
