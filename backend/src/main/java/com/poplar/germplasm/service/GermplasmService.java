package com.poplar.germplasm.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.poplar.germplasm.dto.GermplasmExcelRow;
import com.poplar.germplasm.dto.ImportResultVO;
import com.poplar.germplasm.entity.Germplasm;
import com.poplar.germplasm.mapper.GermplasmMapper;
import com.poplar.germplasm.mapper.GermplasmTagMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GermplasmService {

    private final GermplasmMapper germplasmMapper;
    private final GermplasmTagMapper germplasmTagMapper;
    private final RecommendService recommendService;

    public PageInfo<Germplasm> page(int page, int size, String keyword, String section, String origin) {
        PageHelper.startPage(page, size);
        List<Germplasm> list = germplasmMapper.selectPage(keyword, section, origin);
        return new PageInfo<>(list);
    }

    public Germplasm get(Long id) {
        return germplasmMapper.findById(id);
    }

    @Transactional
    public Germplasm create(Germplasm g) {
        validateCodeUnique(g.getCode(), null);
        germplasmMapper.insert(g);
        return g;
    }

    @Transactional
    public void update(Germplasm g) {
        validateCodeUnique(g.getCode(), g.getId());
        germplasmMapper.update(g);
        recommendService.evictCache(g.getId());
    }

    @Transactional
    public void delete(Long id) {
        germplasmTagMapper.deleteByGermplasmId(id);
        germplasmMapper.deleteById(id);
        recommendService.evictCache(id);
    }

    private void validateCodeUnique(String code, Long excludeId) {
        Germplasm exist = germplasmMapper.findByCode(code);
        if (exist != null && (excludeId == null || !exist.getId().equals(excludeId))) {
            throw new IllegalArgumentException("种质编号已存在");
        }
    }

    @Transactional
    public ImportResultVO importRows(List<GermplasmExcelRow> rows, Long userId) {
        ImportResultVO vo = new ImportResultVO();
        int line = 1;
        for (GermplasmExcelRow row : rows) {
            line++;
            try {
                if (row.getCode() == null || row.getCode().isBlank()) {
                    vo.getErrors().add("第" + line + "行：编号不能为空");
                    vo.setFailed(vo.getFailed() + 1);
                    continue;
                }
                if (row.getName() == null || row.getName().isBlank()) {
                    vo.getErrors().add("第" + line + "行：名称不能为空");
                    vo.setFailed(vo.getFailed() + 1);
                    continue;
                }
                if (germplasmMapper.findByCode(row.getCode().trim()) != null) {
                    vo.getErrors().add("第" + line + "行：编号重复 " + row.getCode());
                    vo.setFailed(vo.getFailed() + 1);
                    continue;
                }
                Germplasm g = new Germplasm();
                g.setCode(row.getCode().trim());
                g.setName(row.getName().trim());
                g.setLatinName(row.getLatinName());
                g.setSection(row.getSection());
                g.setOrigin(row.getOrigin());
                g.setLocation(row.getLocation());
                g.setDescription(row.getDescription());
                g.setCreateBy(userId);
                germplasmMapper.insert(g);
                vo.setSuccess(vo.getSuccess() + 1);
            } catch (Exception e) {
                vo.getErrors().add("第" + line + "行：" + e.getMessage());
                vo.setFailed(vo.getFailed() + 1);
            }
        }
        return vo;
    }
}
