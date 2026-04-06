package com.poplar.germplasm.service;

import com.poplar.germplasm.entity.Germplasm;
import com.poplar.germplasm.entity.Tag;
import com.poplar.germplasm.mapper.TagMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TagSimilarityCalculatorTest {

    @Mock
    TagMapper tagMapper;
    @Mock
    RuleConfigService ruleConfigService;

    @InjectMocks
    TagSimilarityCalculator calculator;

    @Test
    void jaccardAndWeights() {
        when(ruleConfigService.loadWeights()).thenReturn(java.util.Map.of(
                RuleConfigService.Dimension.TAXONOMY, 0.25,
                RuleConfigService.Dimension.GEO, 0.25,
                RuleConfigService.Dimension.TRAIT, 0.25,
                RuleConfigService.Dimension.RELATION, 0.25
        ));
        Germplasm a = new Germplasm();
        a.setId(1L);
        Germplasm b = new Germplasm();
        b.setId(2L);
        Tag t1 = new Tag();
        t1.setName("黑杨派");
        t1.setDimension("TAXONOMY");
        when(tagMapper.selectByGermplasmId(1L)).thenReturn(List.of(t1));
        when(tagMapper.selectByGermplasmId(2L)).thenReturn(List.of(t1));
        double s = calculator.calculate(a, b);
        assertThat(s).isGreaterThan(0);
    }
}
