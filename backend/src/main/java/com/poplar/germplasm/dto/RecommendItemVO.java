package com.poplar.germplasm.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecommendItemVO {
    private Long id;
    private String code;
    private String name;
    /** 综合相似度 0~1 */
    private double score;
    private String reason;
}
