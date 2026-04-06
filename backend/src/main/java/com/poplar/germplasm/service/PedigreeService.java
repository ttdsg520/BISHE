package com.poplar.germplasm.service;

import com.poplar.germplasm.dto.PedigreeNodeVO;
import com.poplar.germplasm.entity.Germplasm;
import com.poplar.germplasm.mapper.GermplasmMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PedigreeService {

    private final GermplasmMapper germplasmMapper;

    /** 以当前种质为根，向下构建子代树（展示选育扩繁关系） */
    public PedigreeNodeVO buildDescendantTree(Long id) {
        Germplasm root = germplasmMapper.findById(id);
        if (root == null) {
            return null;
        }
        return buildNode(root);
    }

    private PedigreeNodeVO buildNode(Germplasm g) {
        PedigreeNodeVO n = new PedigreeNodeVO(g.getName() + "(" + g.getCode() + ")", g.getCode(), g.getId(), new ArrayList<>());
        List<Germplasm> children = germplasmMapper.selectByFatherOrMother(g.getId());
        for (Germplasm c : children) {
            n.getChildren().add(buildNode(c));
        }
        return n;
    }

    public List<Germplasm> ancestors(Long id) {
        return germplasmMapper.selectAncestors(id);
    }

    public List<Germplasm> descendants(Long id) {
        return germplasmMapper.selectDescendants(id);
    }
}
