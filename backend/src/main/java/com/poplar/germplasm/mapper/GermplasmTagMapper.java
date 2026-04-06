package com.poplar.germplasm.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface GermplasmTagMapper {
    int insert(@Param("germplasmId") Long germplasmId, @Param("tagId") Long tagId);

    int deleteByGermplasmId(@Param("germplasmId") Long germplasmId);

    int deleteOne(@Param("germplasmId") Long germplasmId, @Param("tagId") Long tagId);

    List<Long> selectTagIdsByGermplasm(@Param("germplasmId") Long germplasmId);
}
