package com.poplar.germplasm.controller;

import com.poplar.germplasm.common.ApiResponse;
import com.poplar.germplasm.entity.RuleConfig;
import com.poplar.germplasm.mapper.RuleConfigMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/rules")
@RequiredArgsConstructor
public class RuleConfigController {

    private final RuleConfigMapper ruleConfigMapper;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<RuleConfig>> list() {
        return ApiResponse.ok(ruleConfigMapper.selectAll());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> save(@Valid @RequestBody RuleConfig body) {
        ruleConfigMapper.upsert(body);
        return ApiResponse.ok(null);
    }
}
