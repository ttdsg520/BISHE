package com.poplar.germplasm.entity;

import lombok.Data;

@Data
public class RuleConfig {
    private Long id;
    private String configKey;
    private String configValue;
    private String description;
}
