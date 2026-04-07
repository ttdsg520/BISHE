package com.poplar.germplasm.config;

import com.poplar.germplasm.entity.Germplasm;
import com.poplar.germplasm.entity.SysUser;
import com.poplar.germplasm.entity.Tag;
import com.poplar.germplasm.entity.TraitRecord;
import com.poplar.germplasm.mapper.GermplasmMapper;
import com.poplar.germplasm.mapper.GermplasmTagMapper;
import com.poplar.germplasm.mapper.SysUserMapper;
import com.poplar.germplasm.mapper.TagMapper;
import com.poplar.germplasm.mapper.TraitRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final GermplasmMapper germplasmMapper;
    private final TagMapper tagMapper;
    private final GermplasmTagMapper germplasmTagMapper;
    private final TraitRecordMapper traitRecordMapper;

    @Override
    public void run(ApplicationArguments args) {
        if (userMapper.findByUsername("admin") == null) {
            SysUser u = new SysUser();
            u.setUsername("admin");
            u.setPassword(passwordEncoder.encode("admin123"));
            u.setRole("ADMIN");
            u.setEmail("admin@example.com");
            userMapper.insert(u);
        }
        if (germplasmMapper.countAll() == 0) {
            seedGermplasm();
        }
    }

    private void seedGermplasm() {
        Germplasm p1 = new Germplasm();
        p1.setCode("YP-2020-001");
        p1.setName("毛白杨亲本A");
        p1.setLatinName("Populus tomentosa");
        p1.setSection("白杨派");
        p1.setClassification("种");
        p1.setOrigin("山东冠县");
        p1.setLocation("国家种质库");
        p1.setCollectDate(LocalDate.of(2020, 5, 1));
        p1.setDescription("对照亲本");
        p1.setImageUrl("https://picsum.photos/seed/poplar-main-001/600/400");
        p1.setColdResistance("较抗寒");
        p1.setDiseaseResistance("抗病");
        p1.setCrownWidth(new BigDecimal("8.5"));
        p1.setVolume(new BigDecimal("0.1200"));
        germplasmMapper.insert(p1);

        Germplasm p2 = new Germplasm();
        p2.setCode("YP-2020-002");
        p2.setName("银灰杨亲本B");
        p2.setLatinName("Populus alba");
        p2.setSection("白杨派");
        p2.setClassification("种");
        p2.setOrigin("山东冠县");
        p2.setLocation("国家种质库");
        p2.setCollectDate(LocalDate.of(2020, 5, 2));
        p2.setDescription("对照亲本");
        p2.setImageUrl("https://picsum.photos/seed/poplar-main-002/600/400");
        p2.setColdResistance("抗寒");
        p2.setDiseaseResistance("中抗");
        p2.setCrownWidth(new BigDecimal("7.8"));
        p2.setVolume(new BigDecimal("0.0950"));
        germplasmMapper.insert(p2);

        Germplasm hybrid = new Germplasm();
        hybrid.setCode("YP-2021-101");
        hybrid.setName("杂交无性系京杨1号");
        hybrid.setLatinName("Populus × beijingensis 'Jing-1'");
        hybrid.setSection("黑杨派");
        hybrid.setClassification("无性系");
        hybrid.setCloneType("无性系");
        hybrid.setOrigin("北京");
        hybrid.setLocation("试验林");
        hybrid.setFatherId(p1.getId());
        hybrid.setMotherId(p2.getId());
        hybrid.setHybridCombination("毛白杨×银灰杨");
        hybrid.setDescription("试验示范材料");
        hybrid.setImageUrl("https://picsum.photos/seed/poplar-main-101/600/400");
        hybrid.setColdResistance("较抗寒");
        hybrid.setDiseaseResistance("抗病");
        hybrid.setCrownWidth(new BigDecimal("9.2"));
        hybrid.setVolume(new BigDecimal("0.1550"));
        germplasmMapper.insert(hybrid);

        insertTag("白杨派", "TAXONOMY");
        insertTag("黑杨派", "TAXONOMY");
        insertTag("山东冠县", "GEO");
        insertTag("速生", "TRAIT");
        insertTag("杂交组合F1", "RELATION");

        bindIfExists(hybrid.getId(), "黑杨派", "TAXONOMY");
        bindIfExists(p1.getId(), "山东冠县", "GEO");
        bindIfExists(hybrid.getId(), "速生", "TRAIT");

        TraitRecord t1 = new TraitRecord();
        t1.setGermplasmId(hybrid.getId());
        t1.setObservationYear(2022);
        t1.setTraitType("HEIGHT");
        t1.setTraitValue(new BigDecimal("8.5"));
        t1.setTraitUnit("m");
        traitRecordMapper.insert(t1);

        TraitRecord t2 = new TraitRecord();
        t2.setGermplasmId(hybrid.getId());
        t2.setObservationYear(2023);
        t2.setTraitType("HEIGHT");
        t2.setTraitValue(new BigDecimal("12.3"));
        t2.setTraitUnit("m");
        traitRecordMapper.insert(t2);

        TraitRecord t3 = new TraitRecord();
        t3.setGermplasmId(hybrid.getId());
        t3.setObservationYear(2023);
        t3.setTraitType("DBH");
        t3.setTraitValue(new BigDecimal("14.2"));
        t3.setTraitUnit("cm");
        traitRecordMapper.insert(t3);

        for (String type : List.of("CROWN", "VOLUME")) {
            TraitRecord tr = new TraitRecord();
            tr.setGermplasmId(hybrid.getId());
            tr.setObservationYear(2023);
            tr.setTraitType(type);
            tr.setTraitValue(type.equals("CROWN") ? new BigDecimal("7.2") : new BigDecimal("0.22"));
            tr.setTraitUnit(type.equals("CROWN") ? "m" : "m3");
            traitRecordMapper.insert(tr);
        }
    }

    private void insertTag(String name, String dim) {
        Tag t = new Tag();
        t.setName(name);
        t.setDimension(dim);
        try {
            tagMapper.insert(t);
        } catch (Exception ignored) {
        }
    }

    private void bindIfExists(Long gid, String name, String dim) {
        tagMapper.selectAll().stream()
                .filter(x -> name.equals(x.getName()) && dim.equals(x.getDimension()))
                .findFirst()
                .ifPresent(t -> germplasmTagMapper.insert(gid, t.getId()));
    }
}
