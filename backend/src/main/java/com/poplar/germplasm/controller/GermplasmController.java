package com.poplar.germplasm.controller;

import com.alibaba.excel.EasyExcel;
import com.github.pagehelper.PageInfo;
import com.poplar.germplasm.common.ApiResponse;
import com.poplar.germplasm.dto.GermplasmExcelRow;
import com.poplar.germplasm.dto.ImportResultVO;
import com.poplar.germplasm.entity.Germplasm;
import com.poplar.germplasm.service.GermplasmService;
import com.poplar.germplasm.service.QueryLogService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/germplasm")
@RequiredArgsConstructor
public class GermplasmController {

    private final GermplasmService germplasmService;
    private final QueryLogService queryLogService;

    @GetMapping("/page")
    public ApiResponse<PageInfo<Germplasm>> page(@RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "10") int size,
                                                 @RequestParam(required = false) String keyword,
                                                 @RequestParam(required = false) String section,
                                                 @RequestParam(required = false) String origin,
                                                 Authentication auth) {
        if (keyword != null && !keyword.isBlank()) {
            Long uid = null;
            if (auth != null) {
                // 用户名无 id，略；可扩展 JWT 存 uid
            }
            queryLogService.log(keyword, uid);
        }
        return ApiResponse.ok(germplasmService.page(page, size, keyword, section, origin));
    }

    @GetMapping("/{id}")
    public ApiResponse<Germplasm> get(@PathVariable Long id) {
        return ApiResponse.ok(germplasmService.get(id));
    }

    @PostMapping
    public ApiResponse<Germplasm> create(@Valid @RequestBody Germplasm body) {
        return ApiResponse.ok(germplasmService.create(body));
    }

    @PutMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody Germplasm body) {
        body.setId(id);
        germplasmService.update(body);
        return ApiResponse.ok(null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        germplasmService.delete(id);
        return ApiResponse.ok(null);
    }

    @PostMapping("/import")
    public ApiResponse<ImportResultVO> importExcel(@RequestParam("file") MultipartFile file,
                                                   Authentication auth) throws IOException {
        List<GermplasmExcelRow> rows = EasyExcel.read(file.getInputStream())
                .head(GermplasmExcelRow.class)
                .sheet()
                .doReadSync();
        Long uid = null;
        return ApiResponse.ok(germplasmService.importRows(rows, uid));
    }

    @GetMapping("/export")
    public void export(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String section,
                       @RequestParam(required = false) String origin,
                       HttpServletResponse response) throws IOException {
        List<Germplasm> list = germplasmService.page(1, 10000, keyword, section, origin).getList();
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String fn = URLEncoder.encode("种质资源导出.xlsx", StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition", "attachment; filename=" + fn);
        List<GermplasmExcelRow> rows = list.stream().map(g -> {
            GermplasmExcelRow r = new GermplasmExcelRow();
            r.setCode(g.getCode());
            r.setName(g.getName());
            r.setLatinName(g.getLatinName());
            r.setSection(g.getSection());
            r.setOrigin(g.getOrigin());
            r.setLocation(g.getLocation());
            r.setDescription(g.getDescription());
            return r;
        }).toList();
        EasyExcel.write(response.getOutputStream(), GermplasmExcelRow.class).sheet("种质").doWrite(rows);
    }

    @GetMapping("/template")
    public void template(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=template.xlsx");
        EasyExcel.write(response.getOutputStream(), GermplasmExcelRow.class).sheet("模板").doWrite(List.of());
    }
}
