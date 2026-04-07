package com.poplar.germplasm.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class GermplasmExcelRow {
    @ExcelProperty(value = "种质编号", index = 0)
    private String code;
    @ExcelProperty(value = "名称", index = 1)
    private String name;
    @ExcelProperty(value = "拉丁名", index = 2)
    private String latinName;
    @ExcelProperty(value = "派系", index = 3)
    private String section;
    @ExcelProperty(value = "来源地", index = 4)
    private String origin;
    @ExcelProperty(value = "保存地点", index = 5)
    private String location;
    @ExcelProperty(value = "描述", index = 6)
    private String description;
    @ExcelProperty(value = "主图URL", index = 7)
    private String imageUrl;
    @ExcelProperty(value = "抗寒性", index = 8)
    private String coldResistance;
    @ExcelProperty(value = "抗病性", index = 9)
    private String diseaseResistance;
    @ExcelProperty(value = "冠幅", index = 10)
    private BigDecimal crownWidth;
    @ExcelProperty(value = "材积", index = 11)
    private BigDecimal volume;
}
