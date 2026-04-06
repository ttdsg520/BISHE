package com.poplar.germplasm.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SynonymMapper {
    List<String> findSynonymsByWord(@Param("word") String word);
}
