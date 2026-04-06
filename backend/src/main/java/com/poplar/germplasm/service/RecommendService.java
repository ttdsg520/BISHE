package com.poplar.germplasm.service;

import com.poplar.germplasm.dto.RecommendItemVO;
import com.poplar.germplasm.entity.Germplasm;
import com.poplar.germplasm.mapper.GermplasmMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommendService {

    private static final String CACHE_PREFIX = "recommend:";

    private final GermplasmMapper germplasmMapper;
    private final TagSimilarityCalculator similarityCalculator;
    private final RuleConfigService ruleConfigService;
    private final RedisTemplate<String, Object> redisTemplate;

    @SuppressWarnings("unchecked")
    public List<RecommendItemVO> recommend(Long germplasmId, int topN) {
        String key = CACHE_PREFIX + germplasmId;
        List<RecommendItemVO> cached = (List<RecommendItemVO>) redisTemplate.opsForValue().get(key);
        if (cached != null) {
            return cached.stream().limit(topN).collect(Collectors.toList());
        }

        Germplasm src = germplasmMapper.findById(germplasmId);
        if (src == null) {
            return List.of();
        }
        List<Germplasm> all = germplasmMapper.selectAllIds();
        Map<RuleConfigService.Dimension, Double> weights = ruleConfigService.loadWeights();

        List<RecommendItemVO> list = new ArrayList<>();
        for (Germplasm g : all) {
            if (g.getId().equals(germplasmId)) {
                continue;
            }
            Germplasm full = germplasmMapper.findById(g.getId());
            double score = similarityCalculator.calculate(src, full);
            if (score <= 0) {
                continue;
            }
            String reason = similarityCalculator.explain(src, full, weights);
            list.add(new RecommendItemVO(full.getId(), full.getCode(), full.getName(), score, reason));
        }
        list.sort(Comparator.comparingDouble(RecommendItemVO::getScore).reversed());
        List<RecommendItemVO> top = list.stream().limit(Math.max(topN, 10)).collect(Collectors.toList());
        redisTemplate.opsForValue().set(key, top, Duration.ofHours(24));
        return top.stream().limit(topN).collect(Collectors.toList());
    }

    public void evictCache(Long germplasmId) {
        redisTemplate.delete(CACHE_PREFIX + germplasmId);
    }
}
