package com.poplar.germplasm.service;

import com.poplar.germplasm.entity.Tag;
import com.poplar.germplasm.mapper.GermplasmMapper;
import com.poplar.germplasm.mapper.QueryLogMapper;
import com.poplar.germplasm.mapper.SynonymMapper;
import com.poplar.germplasm.mapper.TagMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Score(t) = α × TF-IDF(t) + β × Cooccurrence(t,Q)
 * 候选词：原词、同义词表、标签名匹配、共现日志高频词、轻量拼接扩展。
 */
@Service
@RequiredArgsConstructor
public class QuerySuggestionService {

    private final SynonymMapper synonymMapper;
    private final QueryLogMapper queryLogMapper;
    private final GermplasmMapper germplasmMapper;
    private final RuleConfigService ruleConfigService;
    private final TagMapper tagMapper;

    public record SuggestItem(String word, double score, String source) {}

    public List<SuggestItem> suggest(String keyword, int limit) {
        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }
        double alpha = ruleConfigService.suggestAlpha();
        double beta = ruleConfigService.suggestBeta();
        String kw = keyword.trim();
        String kwLower = kw.toLowerCase(Locale.ROOT);

        Map<String, String> sourceOf = new LinkedHashMap<>();
        Set<String> candidates = new HashSet<>();
        addCand(candidates, sourceOf, kw, "输入");

        List<String> syns = synonymMapper.findSynonymsByWord(kw);
        if (syns != null) {
            for (String s : syns) {
                addCand(candidates, sourceOf, s, "同义词");
            }
        }
        for (Tag t : tagMapper.selectAll()) {
            String n = t.getName();
            if (n == null || n.isBlank()) {
                continue;
            }
            if (n.contains(kw) || kw.contains(n) || n.toLowerCase(Locale.ROOT).contains(kwLower)) {
                addCand(candidates, sourceOf, n, "标签·" + t.getDimension());
            }
        }

        addCand(candidates, sourceOf, kw + " 无性系", "扩展");
        addCand(candidates, sourceOf, kw + " 派", "扩展");

        long nDocs = Math.max(1, germplasmMapper.countAll());
        List<Map<String, Object>> coRows = queryLogMapper.countCooccurrence(kw);
        Map<String, Double> coMap = new HashMap<>();
        for (Map<String, Object> row : coRows) {
            Object term = row.get("term");
            Object cnt = row.get("cnt");
            if (term != null && cnt != null) {
                coMap.put(term.toString(), Double.parseDouble(cnt.toString()));
            }
        }
        double coMax = coMap.values().stream().mapToDouble(Double::doubleValue).max().orElse(1);

        Map<String, SuggestItem> best = new LinkedHashMap<>();
        for (String t : candidates) {
            double sc = scoreTerm(t, nDocs, coMap, coMax, alpha, beta);
            mergeScore(best, t, sc, sourceOf.getOrDefault(t, "综合"));
        }
        for (Map.Entry<String, Double> e : coMap.entrySet()) {
            if (e.getKey().contains(kw) && !candidates.contains(e.getKey())) {
                double sc = scoreTerm(e.getKey(), nDocs, coMap, coMax, alpha, beta);
                mergeScore(best, e.getKey(), sc, "查询日志");
            }
        }

        List<SuggestItem> scored = new ArrayList<>(best.values());
        scored.sort(Comparator.comparingDouble(SuggestItem::score).reversed());
        return scored.stream().limit(limit).toList();
    }

    private double scoreTerm(String t, long nDocs, Map<String, Double> coMap, double coMax, double alpha, double beta) {
        long df = germplasmMapper.countMatchText(t);
        double tfidf = (df / (double) nDocs) * Math.log1p(nDocs / (1.0 + df));
        double co = coMap.getOrDefault(t, 0.0) / coMax;
        return alpha * tfidf + beta * co;
    }

    private static void addCand(Set<String> candidates, Map<String, String> sourceOf, String w, String source) {
        if (w == null || w.isBlank()) {
            return;
        }
        candidates.add(w);
        sourceOf.putIfAbsent(w, source);
    }

    private static void mergeScore(Map<String, SuggestItem> best, String word, double score, String source) {
        SuggestItem cur = best.get(word);
        if (cur == null || score > cur.score()) {
            best.put(word, new SuggestItem(word, score, source));
        }
    }
}
