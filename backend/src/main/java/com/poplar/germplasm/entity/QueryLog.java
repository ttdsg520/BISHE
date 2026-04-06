package com.poplar.germplasm.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class QueryLog {
    private Long id;
    private String queryKeyword;
    private Long userId;
    private LocalDateTime queryTime;
}
