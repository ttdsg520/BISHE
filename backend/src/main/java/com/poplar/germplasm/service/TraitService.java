package com.poplar.germplasm.service;

import com.poplar.germplasm.entity.TraitRecord;
import com.poplar.germplasm.mapper.TraitRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TraitService {

    private final TraitRecordMapper traitRecordMapper;

    public List<TraitRecord> listByGermplasm(Long germplasmId) {
        return traitRecordMapper.findByGermplasmId(germplasmId);
    }

    public List<Map<String, Object>> growthCurve(Long germplasmId, String traitType, Integer startYear, Integer endYear) {
        List<TraitRecord> list = traitRecordMapper.findCurve(germplasmId, traitType, startYear, endYear);
        return list.stream().map(r -> {
            Map<String, Object> m = new HashMap<>();
            m.put("year", r.getObservationYear());
            m.put("value", r.getTraitValue());
            m.put("unit", r.getTraitUnit());
            return m;
        }).collect(Collectors.toList());
    }

    @Transactional
    public void save(TraitRecord r) {
        if (r.getId() == null) {
            traitRecordMapper.insert(r);
        } else {
            traitRecordMapper.update(r);
        }
    }

    @Transactional
    public void delete(Long id) {
        traitRecordMapper.deleteById(id);
    }
}
