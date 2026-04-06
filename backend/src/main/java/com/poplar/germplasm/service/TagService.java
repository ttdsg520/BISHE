package com.poplar.germplasm.service;

import com.poplar.germplasm.entity.Tag;
import com.poplar.germplasm.mapper.GermplasmTagMapper;
import com.poplar.germplasm.mapper.TagMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TagService {

    private final TagMapper tagMapper;
    private final GermplasmTagMapper germplasmTagMapper;
    private final RecommendService recommendService;

    public List<Tag> all() {
        return tagMapper.selectAll();
    }

    @Transactional
    public Tag create(Tag tag) {
        tagMapper.insert(tag);
        return tag;
    }

    @Transactional
    public void delete(Long id) {
        tagMapper.deleteById(id);
    }

    public List<Tag> byGermplasm(Long germplasmId) {
        return tagMapper.selectByGermplasmId(germplasmId);
    }

    @Transactional
    public void bindTags(Long germplasmId, List<Long> tagIds) {
        germplasmTagMapper.deleteByGermplasmId(germplasmId);
        if (tagIds != null) {
            for (Long tid : tagIds) {
                if (tid != null) {
                    germplasmTagMapper.insert(germplasmId, tid);
                }
            }
        }
        recommendService.evictCache(germplasmId);
    }
}
