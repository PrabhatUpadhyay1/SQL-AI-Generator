package com.example.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AskResponse {
    private String sql;
    private List<Map<String, Object>> data;
    private String error;
    private boolean success;

    public AskResponse(String sql, List<Map<String, Object>> data) {
        this.sql = sql;
        this.data = data;
        this.success = true;
    }

    public static AskResponse error(String error) {
        AskResponse response = new AskResponse();
        response.setError(error);
        response.setSuccess(false);
        return response;
    }
}
