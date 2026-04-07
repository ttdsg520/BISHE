package com.poplar.germplasm.mapper;

import com.poplar.germplasm.entity.Germplasm;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface GermplasmMapper {
    Germplasm findById(@Param("id") Long id);

    Germplasm findByCode(@Param("code") String code);

    List<Germplasm> selectPage(@Param("keyword") String keyword,
                               @Param("section") String section,
                               @Param("origin") String origin);

    List<Germplasm> selectAdvanced(@Param("keyword") String keyword,
                                   @Param("section") String section,
                                   @Param("origin") String origin,
                                   @Param("observationYear") Integer observationYear,
                                   @Param("dbhMin") Double dbhMin,
                                   @Param("dbhMax") Double dbhMax,
                                   @Param("heightMin") Double heightMin,
                                   @Param("heightMax") Double heightMax,
                                   @Param("disease") String disease,
                                   @Param("cold") String cold);

    int insert(Germplasm g);

    int update(Germplasm g);

    int deleteById(@Param("id") Long id);

    List<Germplasm> selectAllIds();

    /** 谱系：向上追溯所有祖先（含自身） */
    List<Germplasm> selectAncestors(@Param("id") Long id);

    /** 谱系：向下所有后代（含自身） */
    List<Germplasm> selectDescendants(@Param("id") Long id);

    List<Germplasm> selectByFatherOrMother(@Param("pid") Long pid);

    long countAll();

    long countMatchText(@Param("term") String term);
}
