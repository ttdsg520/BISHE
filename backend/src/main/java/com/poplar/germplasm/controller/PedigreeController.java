package com.poplar.germplasm.controller;

import com.poplar.germplasm.common.ApiResponse;
import com.poplar.germplasm.dto.PedigreeNodeVO;
import com.poplar.germplasm.entity.Germplasm;
import com.poplar.germplasm.service.PedigreeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/germplasm/{id}/pedigree")
@RequiredArgsConstructor
public class PedigreeController {

    private final PedigreeService pedigreeService;

    @GetMapping("/tree")
    public ApiResponse<PedigreeNodeVO> tree(@PathVariable Long id) {
        return ApiResponse.ok(pedigreeService.buildDescendantTree(id));
    }

    @GetMapping("/ancestors")
    public ApiResponse<List<Germplasm>> ancestors(@PathVariable Long id) {
        return ApiResponse.ok(pedigreeService.ancestors(id));
    }

    @GetMapping("/descendants")
    public ApiResponse<List<Germplasm>> descendants(@PathVariable Long id) {
        return ApiResponse.ok(pedigreeService.descendants(id));
    }
}
