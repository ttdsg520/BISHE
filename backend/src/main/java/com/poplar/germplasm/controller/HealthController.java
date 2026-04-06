package com.poplar.germplasm.controller;

import com.poplar.germplasm.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 探活接口：答辩或部署时快速确认服务与数据库是否可用。
 */
@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
public class HealthController {

    private final DataSource dataSource;

    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> health() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("application", "poplar-germplasm-system");
        body.put("status", "UP");
        try (Connection c = dataSource.getConnection()) {
            boolean ok = c.isValid(2);
            body.put("database", ok ? "UP" : "DOWN");
            if (!ok) {
                return ResponseEntity.status(503)
                        .body(new ApiResponse<>(503, "数据库连接无效", body));
            }
        } catch (Exception e) {
            body.put("database", "DOWN");
            body.put("error", e.getClass().getSimpleName());
            return ResponseEntity.status(503)
                    .body(new ApiResponse<>(503, "数据库不可用", body));
        }
        return ResponseEntity.ok(ApiResponse.ok(body));
    }
}
