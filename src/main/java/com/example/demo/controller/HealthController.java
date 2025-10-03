package com.example.demo.controller;

import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
public class HealthController {

    private final DataSource dataSource;

    @GetMapping("/connection-pool")
    public ResponseEntity<Map<String, Object>> getConnectionPoolStatus() {
        Map<String, Object> poolInfo = new HashMap<>();

        if (dataSource instanceof HikariDataSource) {
            HikariDataSource hikariDataSource = (HikariDataSource) dataSource;
            HikariPoolMXBean poolMXBean = hikariDataSource.getHikariPoolMXBean();

            poolInfo.put("poolName", hikariDataSource.getPoolName());
            poolInfo.put("activeConnections", poolMXBean.getActiveConnections());
            poolInfo.put("idleConnections", poolMXBean.getIdleConnections());
            poolInfo.put("totalConnections", poolMXBean.getTotalConnections());
            poolInfo.put("threadsAwaitingConnection", poolMXBean.getThreadsAwaitingConnection());
            poolInfo.put("maximumPoolSize", hikariDataSource.getMaximumPoolSize());
            poolInfo.put("minimumIdle", hikariDataSource.getMinimumIdle());
            poolInfo.put("connectionTimeout", hikariDataSource.getConnectionTimeout());
        }

        return ResponseEntity.ok(poolInfo);
    }

    @GetMapping("/test-connection")
    public ResponseEntity<Map<String, Object>> testDatabaseConnection() {
        Map<String, Object> result = new HashMap<>();

        try (Connection connection = dataSource.getConnection()) {
            result.put("connected", true);
            result.put("catalogName", connection.getCatalog());
            result.put("schema", connection.getSchema());
            result.put("databaseProductName", connection.getMetaData().getDatabaseProductName());
            result.put("databaseProductVersion", connection.getMetaData().getDatabaseProductVersion());
            result.put("driverName", connection.getMetaData().getDriverName());
            result.put("driverVersion", connection.getMetaData().getDriverVersion());
            result.put("maxConnections", connection.getMetaData().getMaxConnections());
        } catch (SQLException e) {
            result.put("connected", false);
            result.put("error", e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

}
