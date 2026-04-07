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

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class GermplasmService {

    private static final Set<String> SECTIONS = Set.of("黑杨派", "青杨派", "白杨派");
    private static final Set<String> COLD = Set.of("抗寒", "较抗寒", "敏感");
    private static final Set<String> DISEASE = Set.of("抗病", "中抗", "感病");

    private final GermplasmMapper germplasmMapper;
    private final GermplasmTagMapper germplasmTagMapper;
    private final RecommendService recommendService;

    public PageInfo<Germplasm> page(int page, int size, String keyword, String section, String origin) {
        PageHelper.startPage(page, size);
        List<Germplasm> list = germplasmMapper.selectPage(keyword, section, origin);
        return new PageInfo<>(list);
    }

    public PageInfo<Germplasm> advancedSearch(int page, int size,
                                              String keyword, String section, String origin,
                                              Integer observationYear, Double dbhMin, Double dbhMax,
                                              Double heightMin, Double heightMax, String disease, String cold) {
        PageHelper.startPage(page, size);
        List<Germplasm> list = germplasmMapper.selectAdvanced(keyword, section, origin, observationYear,
                dbhMin, dbhMax, heightMin, heightMax, disease, cold);
        return new PageInfo<>(list);
    }

    public Germplasm get(Long id) {
        return germplasmMapper.findById(id);
    }

    @Transactional
    public Germplasm create(Germplasm g) {
        validateCodeUnique(g.getCode(), null);
        normalizeGermplasm(g);
        germplasmMapper.insert(g);
        return g;
    }

    @Transactional
    public void update(Germplasm g) {
        validateCodeUnique(g.getCode(), g.getId());
        normalizeGermplasm(g);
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

    private void normalizeGermplasm(Germplasm g) {
        if (g.getImageUrl() != null) {
            g.setImageUrl(g.getImageUrl().trim());
            if (g.getImageUrl().isEmpty()) {
                g.setImageUrl(null);
            }
        }
        if (g.getColdResistance() != null) {
            g.setColdResistance(g.getColdResistance().trim());
        }
        if (g.getDiseaseResistance() != null) {
            g.setDiseaseResistance(g.getDiseaseResistance().trim());
        }
    }

    @Transactional
    public ImportResultVO importRows(List<GermplasmExcelRow> rows, Long userId) {
        ImportResultVO vo = new ImportResultVO();
        if (rows == null || rows.isEmpty()) {
            vo.getErrors().add("Excel 无数据行");
            return vo;
        }
        int line = 1;
        for (GermplasmExcelRow row : rows) {
            line++;
            try {
                if (isRowEmpty(row)) {
                    continue;
                }
                if (row.getCode() == null || row.getCode().isBlank()) {
                    vo.getErrors().add("第" + line + "行：种质编号不能为空");
                    vo.setFailed(vo.getFailed() + 1);
                    continue;
                }
                if (row.getName() == null || row.getName().isBlank()) {
                    vo.getErrors().add("第" + line + "行：名称不能为空");
                    vo.setFailed(vo.getFailed() + 1);
                    continue;
                }
                String code = row.getCode().trim();
                if (germplasmMapper.findByCode(code) != null) {
                    vo.getErrors().add("第" + line + "行：编号已存在 " + code);
                    vo.setFailed(vo.getFailed() + 1);
                    continue;
                }
                String section = trimOrNull(row.getSection());
                if (section != null && !SECTIONS.contains(section)) {
                    vo.getErrors().add("第" + line + "行：派系应为 黑杨派/青杨派/白杨派，当前：" + section);
                    vo.setFailed(vo.getFailed() + 1);
                    continue;
                }
                String cold = trimOrNull(row.getColdResistance());
                if (cold != null && !COLD.contains(cold)) {
                    vo.getErrors().add("第" + line + "行：抗寒性应为 抗寒/较抗寒/敏感");
                    vo.setFailed(vo.getFailed() + 1);
                    continue;
                }
                String disease = trimOrNull(row.getDiseaseResistance());
                if (disease != null && !DISEASE.contains(disease)) {
                    vo.getErrors().add("第" + line + "行：抗病性应为 抗病/中抗/感病");
                    vo.setFailed(vo.getFailed() + 1);
                    continue;
                }
                BigDecimal crown = row.getCrownWidth();
                BigDecimal vol = row.getVolume();
                if (crown != null && crown.compareTo(BigDecimal.ZERO) < 0) {
                    vo.getErrors().add("第" + line + "行：冠幅不能为负");
                    vo.setFailed(vo.getFailed() + 1);
                    continue;
                }
                if (vol != null && vol.compareTo(BigDecimal.ZERO) < 0) {
                    vo.getErrors().add("第" + line + "行：材积不能为负");
                    vo.setFailed(vo.getFailed() + 1);
                    continue;
                }

                Germplasm g = new Germplasm();
                g.setCode(code);
                g.setName(row.getName().trim());
                g.setLatinName(trimOrNull(row.getLatinName()));
                g.setSection(section);
                g.setOrigin(trimOrNull(row.getOrigin()));
                g.setLocation(trimOrNull(row.getLocation()));
                g.setDescription(trimOrNull(row.getDescription()));
                g.setImageUrl(trimOrNull(row.getImageUrl()));
                g.setColdResistance(cold);
                g.setDiseaseResistance(disease);
                g.setCrownWidth(crown);
                g.setVolume(vol);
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

    private static boolean isRowEmpty(GermplasmExcelRow row) {
        return (row.getCode() == null || row.getCode().isBlank())
                && (row.getName() == null || row.getName().isBlank())
                && row.getLatinName() == null
                && row.getSection() == null
                && row.getOrigin() == null;
    }

    private static String trimOrNull(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
