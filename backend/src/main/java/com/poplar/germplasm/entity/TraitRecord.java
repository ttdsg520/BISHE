package com.poplar.germplasm.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TraitRecord {
    private Long id;
    private Long germplasmId;
    private Integer observationYear;
    private String traitType;
    private BigDecimal traitValue;
    private String traitUnit;
    private String recorder;
    private String remark;
    private LocalDateTime createTime;
}
