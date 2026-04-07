package com.poplar.germplasm.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Set<String> ALLOW_EXT = Set.of("jpg", "jpeg", "png", "webp");

    @Value("${upload.path:./upload}")
    private String uploadPath;

    public String save(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }
        String original = file.getOriginalFilename();
        String ext = ext(original);
        if (!ALLOW_EXT.contains(ext.toLowerCase())) {
            throw new IllegalArgumentException("仅支持 jpg/jpeg/png/webp");
        }
        Path dir = Paths.get(uploadPath, LocalDate.now().toString());
        Files.createDirectories(dir);
        String name = System.currentTimeMillis() + "_" + UUID.randomUUID().toString().replace("-", "") + "." + ext;
        Path target = dir.resolve(name);
        file.transferTo(target);
        String rel = "/upload/" + LocalDate.now() + "/" + name;
        return rel.replace("\\", "/");
    }

    private String ext(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1);
    }
}
