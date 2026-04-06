package com.poplar.germplasm.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Tag {
    private Long id;
    private String name;
    /** TAXONOMY / GEO / TRAIT / RELATION */
    private String dimension;
    private LocalDateTime createTime;
}
