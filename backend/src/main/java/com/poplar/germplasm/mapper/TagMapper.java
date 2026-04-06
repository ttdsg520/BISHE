package com.poplar.germplasm.mapper;

import com.poplar.germplasm.entity.Tag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TagMapper {
    List<Tag> selectAll();

    Tag findById(@Param("id") Long id);

    int insert(Tag tag);

    int deleteById(@Param("id") Long id);

    List<Tag> selectByGermplasmId(@Param("germplasmId") Long germplasmId);
}
