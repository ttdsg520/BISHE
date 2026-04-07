package com.poplar.germplasm.service;

import com.poplar.germplasm.entity.Germplasm;
import com.poplar.germplasm.entity.Tag;
import com.poplar.germplasm.mapper.TagMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 论文公式：S(Ri,Rj) = Σ wk × match(Tik, Tjk)
 * match 采用各维度标签集合的 Jaccard 相似度；RELATION 维度若无标签则回退为亲本 ID 匹配。
 * 另对同属、同来源地、抗性一致等给予小幅加分，避免无标签时相似度恒为 0。
 */
@Component
@RequiredArgsConstructor
public class TagSimilarityCalculator {

    private final TagMapper tagMapper;
    private final RuleConfigService ruleConfigService;

    public double calculate(Germplasm a, Germplasm b) {
        Map<RuleConfigService.Dimension, Double> weights = ruleConfigService.loadWeights();
        double sum = 0;
        for (RuleConfigService.Dimension dim : RuleConfigService.Dimension.values()) {
            double w = weights.getOrDefault(dim, 0.25);
            double m = matchDimension(dim, a, b);
            sum += w * m;
        }
        double bonus = phenotypeAndGeoBonus(a, b);
        return Math.min(1.0, sum + bonus);
    }

    private double phenotypeAndGeoBonus(Germplasm a, Germplasm b) {
        double bonus = 0;
        if (a.getSection() != null && a.getSection().equals(b.getSection())) {
            bonus += 0.10;
        }
        if (a.getOrigin() != null && b.getOrigin() != null && a.getOrigin().equals(b.getOrigin())) {
            bonus += 0.06;
        }
        if (a.getColdResistance() != null && a.getColdResistance().equals(b.getColdResistance())) {
            bonus += 0.05;
        }
        if (a.getDiseaseResistance() != null && a.getDiseaseResistance().equals(b.getDiseaseResistance())) {
            bonus += 0.05;
        }
        return Math.min(0.22, bonus);
    }

    private double matchDimension(RuleConfigService.Dimension dim, Germplasm a, Germplasm b) {
        if (dim == RuleConfigService.Dimension.RELATION) {
            return relationMatch(a, b);
        }
        String d = dim.name();
        List<Tag> ta = tagMapper.selectByGermplasmId(a.getId()).stream()
                .filter(t -> d.equals(t.getDimension())).toList();
        List<Tag> tb = tagMapper.selectByGermplasmId(b.getId()).stream()
                .filter(t -> d.equals(t.getDimension())).toList();
        Set<String> sa = ta.stream().map(Tag::getName).collect(Collectors.toSet());
        Set<String> sb = tb.stream().map(Tag::getName).collect(Collectors.toSet());
        return jaccard(sa, sb);
    }

    private double relationMatch(Germplasm a, Germplasm b) {
        double parentScore = 0;
        if (a.getFatherId() != null && a.getFatherId().equals(b.getFatherId())) {
            parentScore = Math.max(parentScore, 0.6);
        }
        if (a.getMotherId() != null && a.getMotherId().equals(b.getMotherId())) {
            parentScore = Math.max(parentScore, 0.6);
        }
        if (a.getFatherId() != null && (a.getFatherId().equals(b.getMotherId()))) {
            parentScore = Math.max(parentScore, 0.3);
        }
        if (a.getMotherId() != null && (a.getMotherId().equals(b.getFatherId()))) {
            parentScore = Math.max(parentScore, 0.3);
        }
        List<Tag> ta = tagMapper.selectByGermplasmId(a.getId()).stream()
                .filter(t -> "RELATION".equals(t.getDimension())).toList();
        List<Tag> tb = tagMapper.selectByGermplasmId(b.getId()).stream()
                .filter(t -> "RELATION".equals(t.getDimension())).toList();
        Set<String> sa = ta.stream().map(Tag::getName).collect(Collectors.toSet());
        Set<String> sb = tb.stream().map(Tag::getName).collect(Collectors.toSet());
        double jac = jaccard(sa, sb);
        return Math.min(1.0, parentScore + jac * 0.4);
    }

    private double jaccard(Set<String> a, Set<String> b) {
        if (a.isEmpty() && b.isEmpty()) {
            return 0;
        }
        Set<String> inter = new HashSet<>(a);
        inter.retainAll(b);
        Set<String> union = new HashSet<>(a);
        union.addAll(b);
        return union.isEmpty() ? 0 : (double) inter.size() / union.size();
    }

    /** 生成可解释理由文本 */
    public String explain(Germplasm source, Germplasm target, Map<RuleConfigService.Dimension, Double> weights) {
        StringBuilder sb = new StringBuilder();
        for (RuleConfigService.Dimension dim : RuleConfigService.Dimension.values()) {
            double w = weights.getOrDefault(dim, 0.25);
            double m = switch (dim) {
                case RELATION -> relationMatch(source, target);
                default -> {
                    List<Tag> ts = tagMapper.selectByGermplasmId(source.getId());
                    List<Tag> tt = tagMapper.selectByGermplasmId(target.getId());
                    String d = dim.name();
                    Set<String> sa = ts.stream().filter(t -> d.equals(t.getDimension())).map(Tag::getName).collect(Collectors.toSet());
                    Set<String> sbSet = tt.stream().filter(t -> d.equals(t.getDimension())).map(Tag::getName).collect(Collectors.toSet());
                    yield jaccard(sa, sbSet);
                }
            };
            if (m > 0.01) {
                sb.append(String.format("[%s 维度 权重%.2f 匹配度%.2f] ", dim.name(), w, m));
            }
        }
        if (source.getOrigin() != null && source.getOrigin().equals(target.getOrigin())) {
            sb.append("同来源地;");
        }
        if (source.getSection() != null && source.getSection().equals(target.getSection())) {
            sb.append("同属").append(source.getSection()).append(";");
        }
        if (source.getColdResistance() != null && source.getColdResistance().equals(target.getColdResistance())) {
            sb.append("抗寒性一致;");
        }
        if (source.getDiseaseResistance() != null && source.getDiseaseResistance().equals(target.getDiseaseResistance())) {
            sb.append("抗病性一致;");
        }
        return sb.length() > 0 ? sb.toString() : "综合标签、谱系与抗性相似";
    }
}
