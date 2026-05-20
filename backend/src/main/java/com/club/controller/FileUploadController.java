package com.club.controller;

import com.club.common.Result;
import com.club.util.PermissionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/file")
public class FileUploadController {

    @Value("${file.upload-dir:uploads/}")
    private String uploadDir;

    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
            ".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp",
            ".pdf", ".doc", ".docx", ".xls", ".xlsx", ".ppt", ".pptx",
            ".txt", ".zip", ".rar", ".7z"
    );

    @PostMapping("/upload")
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        String identity = PermissionUtil.getIdentity(request);
        if (identity == null) {
            return Result.unauthorized("请先登录");
        }

        if (file.isEmpty()) {
            return Result.fail("文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        }

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            log.warn("Blocked upload of disallowed file type: {} by user {}", originalFilename, identity);
            return Result.fail("不支持的文件类型，仅支持图片、文档和压缩文件");
        }

        String fileName = UUID.randomUUID().toString().replace("-", "") + extension;
        File dest = new File(uploadDir + fileName);

        if (!dest.getParentFile().exists()) {
            dest.getParentFile().mkdirs();
        }

        try {
            file.transferTo(dest);
            log.info("File uploaded: {} by user {}", fileName, identity);
            Map<String, String> data = new HashMap<>();
            data.put("fileName", fileName);
            data.put("originalName", originalFilename);
            data.put("url", "/uploads/" + fileName);
            return Result.success(data);
        } catch (IOException e) {
            log.error("File upload failed: {}", e.getMessage());
            return Result.fail("文件上传失败: " + e.getMessage());
        }
    }
}
