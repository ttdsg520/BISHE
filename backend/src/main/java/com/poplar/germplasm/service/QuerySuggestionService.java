package com.poplar.germplasm.service;

import com.poplar.germplasm.mapper.GermplasmMapper;
import com.poplar.germplasm.mapper.QueryLogMapper;
import com.poplar.germplasm.mapper.SynonymMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Score(t) = α × TF-IDF(t) + β × Cooccurrence(t,Q)
 * TF-IDF 简化为：词 t 在种质文本字段中的出现强度；IDF 用 log(N/(1+df))。
 */
@Service
@RequiredArgsConstructor
public class QuerySuggestionService {

    private final SynonymMapper synonymMapper;
    private final QueryLogMapper queryLogMapper;
    private final GermplasmMapper germplasmMapper;
    private final RuleConfigService ruleConfigService;

    public record SuggestItem(String word, double score) {}

    public List<SuggestItem> suggest(String keyword, int limit) {
        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }
        double alpha = ruleConfigService.suggestAlpha();
        double beta = ruleConfigService.suggestBeta();

        Set<String> candidates = new HashSet<>();
        candidates.add(keyword.trim());
        List<String> syns = synonymMapper.findSynonymsByWord(keyword.trim());
        if (syns != null) {
            candidates.addAll(syns);
        }
        candidates.add(keyword + " 无性系");
        candidates.add(keyword + " 派");

        long N = Math.max(1, germplasmMapper.countAll());
        List<Map<String, Object>> coRows = queryLogMapper.countCooccurrence(keyword);
        Map<String, Double> coMap = new HashMap<>();
        for (Map<String, Object> row : coRows) {
            Object term = row.get("term");
            Object cnt = row.get("cnt");
            if (term != null && cnt != null) {
                coMap.put(term.toString(), Double.parseDouble(cnt.toString()));
            }
        }
        double coMax = coMap.values().stream().mapToDouble(Double::doubleValue).max().orElse(1);

        List<SuggestItem> scored = new ArrayList<>();
        for (String t : candidates) {
            long df = germplasmMapper.countMatchText(t);
            double tfidf = (df / (double) N) * Math.log1p(N / (1.0 + df));
            double co = coMap.getOrDefault(t, 0.0) / coMax;
            double score = alpha * tfidf + beta * co;
            scored.add(new SuggestItem(t, score));
        }
        for (Map.Entry<String, Double> e : coMap.entrySet()) {
            if (e.getKey().contains(keyword) && candidates.stream().noneMatch(c -> c.equals(e.getKey()))) {
                String t = e.getKey();
                long df = germplasmMapper.countMatchText(t);
                double tfidf = (df / (double) N) * Math.log1p(N / (1.0 + df));
                double co = e.getValue() / coMax;
                scored.add(new SuggestItem(t, alpha * tfidf + beta * co));
            }
        }

        scored.sort(Comparator.comparingDouble(SuggestItem::score).reversed());
        return scored.stream().limit(limit).toList();
    }
}
