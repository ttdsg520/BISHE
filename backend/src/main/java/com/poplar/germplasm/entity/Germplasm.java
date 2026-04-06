package com.poplar.germplasm.entity;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Germplasm {
    private Long id;
    @NotBlank
    private String code;
    @NotBlank
    private String name;
    private String latinName;
    private String section;
    private String classification;
    private String cloneType;
    private String origin;
    private LocalDate collectDate;
    private String location;
    private String storageStatus;
    private Long fatherId;
    private Long motherId;
    private String hybridCombination;
    private String chromosomeInfo;
    private String description;
    private Long createBy;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
