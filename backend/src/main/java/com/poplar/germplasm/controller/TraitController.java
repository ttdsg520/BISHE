package com.poplar.germplasm.controller;

import com.poplar.germplasm.common.ApiResponse;
import com.poplar.germplasm.entity.TraitRecord;
import com.poplar.germplasm.service.TraitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/germplasm/{germplasmId}/traits")
@RequiredArgsConstructor
public class TraitController {

    private final TraitService traitService;

    @GetMapping
    public ApiResponse<List<TraitRecord>> list(@PathVariable Long germplasmId) {
        return ApiResponse.ok(traitService.listByGermplasm(germplasmId));
    }

    @GetMapping("/curve")
    public ApiResponse<List<Map<String, Object>>> curve(@PathVariable Long germplasmId,
                                                        @RequestParam String traitType,
                                                        @RequestParam(required = false) Integer startYear,
                                                        @RequestParam(required = false) Integer endYear) {
        return ApiResponse.ok(traitService.growthCurve(germplasmId, traitType, startYear, endYear));
    }

    @PostMapping
    public ApiResponse<Void> save(@PathVariable Long germplasmId, @Valid @RequestBody TraitRecord body) {
        body.setGermplasmId(germplasmId);
        traitService.save(body);
        return ApiResponse.ok(null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        traitService.delete(id);
        return ApiResponse.ok(null);
    }
}
