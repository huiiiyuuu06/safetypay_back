package com.example.demo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
public class ConnectionTestController {

    private final DataSource dataSource;

    @GetMapping("/max-connections")
    public ResponseEntity<Map<String, Object>> testMaxConnections(
            @RequestParam(defaultValue = "50") int maxAttempts) {

        Map<String, Object> result = new HashMap<>();
        List<Connection> connections = new ArrayList<>();
        int successfulConnections = 0;
        String errorMessage = null;

        try {
            for (int i = 0; i < maxAttempts; i++) {
                try {
                    Connection conn = dataSource.getConnection();
                    connections.add(conn);
                    successfulConnections++;
                } catch (Exception e) {
                    errorMessage = e.getMessage();
                    break;
                }
            }

            result.put("successfulConnections", successfulConnections);
            result.put("maxAttempts", maxAttempts);

            if (errorMessage != null) {
                result.put("errorMessage", errorMessage);
                result.put("reachedLimit", true);
            } else {
                result.put("reachedLimit", false);
            }

        } finally {
            // 關閉所有連線
            for (Connection conn : connections) {
                try {
                    if (conn != null && !conn.isClosed()) {
                        conn.close();
                    }
                } catch (Exception e) {
                    // ignore
                }
            }
            result.put("connectionsReleased", connections.size());
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/oracle-limits")
    public ResponseEntity<Map<String, Object>> getOracleLimits() {
        Map<String, Object> result = new HashMap<>();

        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {

            // 查詢 sessions 限制
            ResultSet rs = stmt.executeQuery(
                "SELECT name, value FROM v$parameter WHERE name IN ('sessions', 'processes')");

            while (rs.next()) {
                result.put(rs.getString("name"), rs.getString("value"));
            }
            rs.close();

            // 查詢當前 session 數量
            rs = stmt.executeQuery(
                "SELECT COUNT(*) as current_sessions FROM v$session");

            if (rs.next()) {
                result.put("current_sessions", rs.getInt("current_sessions"));
            }
            rs.close();

            // 查詢當前 process 數量
            rs = stmt.executeQuery(
                "SELECT COUNT(*) as current_processes FROM v$process");

            if (rs.next()) {
                result.put("current_processes", rs.getInt("current_processes"));
            }
            rs.close();

            result.put("success", true);

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

}
