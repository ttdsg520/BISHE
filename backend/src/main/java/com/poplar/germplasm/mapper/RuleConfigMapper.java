package com.poplar.germplasm.mapper;

import com.poplar.germplasm.entity.RuleConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RuleConfigMapper {
    List<RuleConfig> selectAll();

    RuleConfig findByKey(@Param("key") String key);

    int upsert(RuleConfig c);
}
