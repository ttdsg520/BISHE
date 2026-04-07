package com.poplar.germplasm.entity;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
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
    /** 主图 URL（本地上传路径或外链） */
    private String imageUrl;
    /** 抗寒 / 较抗寒 / 敏感 */
    private String coldResistance;
    /** 抗病 / 中抗 / 感病 */
    private String diseaseResistance;
    private BigDecimal crownWidth;
    private BigDecimal volume;
    private Long createBy;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /** 高级筛选：最新观测年、性状（来自 trait_record） */
    private Integer observationYear;
    private BigDecimal dbh;
    private BigDecimal height;
    /** 列表展示：与 disease_resistance 同义 */
    private String disease;
    private String cold;
}
