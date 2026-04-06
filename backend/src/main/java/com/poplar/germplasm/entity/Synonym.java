package com.poplar.germplasm.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Synonym {
    private Long id;
    private String word;
    private String synonymWord;
    private LocalDateTime createTime;
}
