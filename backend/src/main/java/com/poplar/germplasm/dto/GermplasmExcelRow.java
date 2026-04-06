package com.poplar.germplasm.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class GermplasmExcelRow {
    @ExcelProperty("种质编号")
    private String code;
    @ExcelProperty("名称")
    private String name;
    @ExcelProperty("拉丁名")
    private String latinName;
    @ExcelProperty("派系")
    private String section;
    @ExcelProperty("来源地")
    private String origin;
    @ExcelProperty("保存地点")
    private String location;
    @ExcelProperty("描述")
    private String description;
}
