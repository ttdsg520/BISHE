package com.poplar.germplasm.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SysOperationLog {
    private Long id;
    private String username;
    private String operation;
    private String detail;
    private String ip;
    private LocalDateTime createTime;
}
