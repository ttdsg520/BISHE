package com.poplar.germplasm.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface QueryLogMapper {
    int insert(@Param("queryKeyword") String queryKeyword, @Param("userId") Long userId);

    /** 与关键词共现的其它查询词频次（简化：同日志中出现过的其它词） */
    List<java.util.Map<String, Object>> countCooccurrence(@Param("keyword") String keyword);
}
