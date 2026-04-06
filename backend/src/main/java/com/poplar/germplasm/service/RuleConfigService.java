package com.poplar.germplasm.service;

import com.poplar.germplasm.entity.RuleConfig;
import com.poplar.germplasm.mapper.RuleConfigMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RuleConfigService {

    public enum Dimension {
        TAXONOMY, GEO, TRAIT, RELATION
    }

    private final RuleConfigMapper ruleConfigMapper;

    @Value("${recommend.weights.TAXONOMY:0.25}")
    private double wTaxonomy;
    @Value("${recommend.weights.GEO:0.25}")
    private double wGeo;
    @Value("${recommend.weights.TRAIT:0.25}")
    private double wTrait;
    @Value("${recommend.weights.RELATION:0.25}")
    private double wRelation;

    public Map<Dimension, Double> loadWeights() {
        Map<Dimension, Double> map = new HashMap<>();
        for (Dimension d : EnumSet.allOf(Dimension.class)) {
            String key = "weight." + d.name();
            RuleConfig rc = ruleConfigMapper.findByKey(key);
            double def = switch (d) {
                case TAXONOMY -> wTaxonomy;
                case GEO -> wGeo;
                case TRAIT -> wTrait;
                case RELATION -> wRelation;
            };
            if (rc != null && rc.getConfigValue() != null) {
                try {
                    map.put(d, Double.parseDouble(rc.getConfigValue()));
                } catch (NumberFormatException e) {
                    map.put(d, def);
                }
            } else {
                map.put(d, def);
            }
        }
        return map;
    }

    public double suggestAlpha() {
        RuleConfig rc = ruleConfigMapper.findByKey("suggest.alpha");
        if (rc != null) {
            try {
                return Double.parseDouble(rc.getConfigValue());
            } catch (NumberFormatException ignored) {
            }
        }
        return 0.6;
    }

    public double suggestBeta() {
        RuleConfig rc = ruleConfigMapper.findByKey("suggest.beta");
        if (rc != null) {
            try {
                return Double.parseDouble(rc.getConfigValue());
            } catch (NumberFormatException ignored) {
            }
        }
        return 0.4;
    }
}
