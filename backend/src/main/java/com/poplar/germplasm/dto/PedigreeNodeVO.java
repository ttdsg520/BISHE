package com.poplar.germplasm.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/** ECharts 树图节点 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PedigreeNodeVO {
    private String name;
    private String code;
    private Long id;
    private List<PedigreeNodeVO> children = new ArrayList<>();
}
