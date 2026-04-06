package com.poplar.germplasm.controller;

import com.poplar.germplasm.common.ApiResponse;
import com.poplar.germplasm.dto.RecommendItemVO;
import com.poplar.germplasm.service.RecommendService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommend")
@RequiredArgsConstructor
public class RecommendController {

    private final RecommendService recommendService;

    @GetMapping("/{germplasmId}")
    public ApiResponse<List<RecommendItemVO>> recommend(@PathVariable Long germplasmId,
                                                      @RequestParam(defaultValue = "5") int topN) {
        return ApiResponse.ok(recommendService.recommend(germplasmId, topN));
    }
}
