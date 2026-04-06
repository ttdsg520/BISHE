package com.poplar.germplasm.controller;

import com.poplar.germplasm.common.ApiResponse;
import com.poplar.germplasm.entity.Tag;
import com.poplar.germplasm.service.TagService;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    @GetMapping("/tags/list")
    public ApiResponse<List<Tag>> list() {
        return ApiResponse.ok(tagService.all());
    }

    @PostMapping("/tags")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Tag> create(@Valid @RequestBody Tag tag) {
        return ApiResponse.ok(tagService.create(tag));
    }

    @DeleteMapping("/tags/{tagId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long tagId) {
        tagService.delete(tagId);
        return ApiResponse.ok(null);
    }

    @GetMapping("/germplasm/{id}/tags")
    public ApiResponse<List<Tag>> ofGermplasm(@PathVariable Long id) {
        return ApiResponse.ok(tagService.byGermplasm(id));
    }

    @PostMapping("/germplasm/{id}/tags")
    public ApiResponse<Void> bind(@PathVariable Long id, @RequestBody TagBindRequest req) {
        tagService.bindTags(id, req.getTagIds());
        return ApiResponse.ok(null);
    }

    @Data
    public static class TagBindRequest {
        private List<Long> tagIds;
    }
}
