package com.poplar.germplasm.controller;

import com.poplar.germplasm.common.ApiResponse;
import com.poplar.germplasm.service.QueryLogService;
import com.poplar.germplasm.service.QuerySuggestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final QuerySuggestionService querySuggestionService;
    private final QueryLogService queryLogService;

    @GetMapping("/suggest")
    public ApiResponse<List<Map<String, Object>>> suggest(@RequestParam String keyword,
                                                          @RequestParam(defaultValue = "8") int limit) {
        queryLogService.log(keyword, null);
        List<QuerySuggestionService.SuggestItem> items = querySuggestionService.suggest(keyword, limit);
        List<Map<String, Object>> out = items.stream().map(s -> {
            Map<String, Object> m = new java.util.LinkedHashMap<>();
            m.put("word", s.word());
            m.put("score", s.score());
            m.put("source", s.source());
            return m;
        }).collect(Collectors.toList());
        return ApiResponse.ok(out);
    }
}
