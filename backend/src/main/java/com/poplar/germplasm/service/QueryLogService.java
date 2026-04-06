package com.poplar.germplasm.service;

import com.poplar.germplasm.mapper.QueryLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class QueryLogService {

    private final QueryLogMapper queryLogMapper;

    public void log(String keyword, Long userId) {
        if (keyword == null || keyword.isBlank()) {
            return;
        }
        queryLogMapper.insert(keyword.trim(), userId);
    }
}
