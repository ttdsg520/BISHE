package com.poplar.germplasm.mapper;

import com.poplar.germplasm.entity.TraitRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TraitRecordMapper {
    List<TraitRecord> findByGermplasmId(@Param("germplasmId") Long germplasmId);

    List<TraitRecord> findCurve(@Param("germplasmId") Long germplasmId,
                                @Param("traitType") String traitType,
                                @Param("startYear") Integer startYear,
                                @Param("endYear") Integer endYear);

    int insert(TraitRecord r);

    int update(TraitRecord r);

    int deleteById(@Param("id") Long id);

    int deleteByGermplasmId(@Param("germplasmId") Long germplasmId);
}
