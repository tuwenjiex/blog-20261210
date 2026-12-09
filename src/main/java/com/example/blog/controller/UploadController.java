package com.example.blog.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 富文本编辑器上传接口（wangEditor v5 协议）。
 */
@RestController
public class UploadController {

    private static final Logger log = LoggerFactory.getLogger(UploadController.class);

    private static final Set<String> IMAGE_EXTS = new HashSet<>(Arrays.asList(
            "jpg", "jpeg", "png", "gif", "webp", "bmp"
    ));

    private static final Set<String> VIDEO_EXTS = new HashSet<>(Arrays.asList(
            "mp4", "webm", "ogg", "mov", "m4v"
    ));

    private static final long MAX_IMAGE_SIZE = 10L * 1024 * 1024;
    private static final long MAX_VIDEO_SIZE = 100L * 1024 * 1024;

    private final Path uploadRoot;

    public UploadController(@Value("${app.upload.dir:uploads}") String uploadDir) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @PostMapping("/api/uploads/image")
    public Map<String, Object> uploadImage(@RequestParam("file") MultipartFile file,
                                           HttpServletRequest request) {
        return store(file, "images", IMAGE_EXTS, MAX_IMAGE_SIZE, request);
    }

    @PostMapping("/api/uploads/video")
    public Map<String, Object> uploadVideo(@RequestParam("file") MultipartFile file,
                                           HttpServletRequest request) {
        return store(file, "videos", VIDEO_EXTS, MAX_VIDEO_SIZE, request);
    }

    private Map<String, Object> store(MultipartFile file,
                                      String category,
                                      Set<String> allowedExts,
                                      long maxSize,
                                      HttpServletRequest request) {
        if (file == null || file.isEmpty()) {
            return error("请选择要上传的文件");
        }
        if (file.getSize() > maxSize) {
            return error("文件过大，最大允许 " + (maxSize / 1024 / 1024) + "MB");
        }

        String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "" : file.getOriginalFilename());
        String ext = extension(original);
        if (!allowedExts.contains(ext)) {
            return error("不支持的文件类型: " + ext);
        }

        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String filename = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        Path dir = uploadRoot.resolve(category).resolve(date).normalize();

        try {
            Files.createDirectories(dir);
            Path target = dir.resolve(filename).normalize();
            if (!target.startsWith(uploadRoot)) {
                return error("非法的文件路径");
            }
            file.transferTo(target.toFile());

            String url = buildUrl(request, "/uploads/" + category + "/" + date + "/" + filename);
            log.info("文件上传成功: category={}, name={}, size={}, url={}", category, original, file.getSize(), url);

            Map<String, Object> data = new HashMap<>();
            data.put("url", url);
            // 兼容 wangEditor 图片/视频返回字段
            data.put("alt", original);
            data.put("href", url);
            data.put("poster", "");

            Map<String, Object> resp = new HashMap<>();
            resp.put("errno", 0);
            resp.put("data", data);
            return resp;
        } catch (IOException e) {
            log.error("文件上传失败: name={}, category={}", original, category, e);
            return error("文件保存失败，请稍后重试");
        }
    }

    private Map<String, Object> error(String message) {
        Map<String, Object> resp = new HashMap<>();
        resp.put("errno", 1);
        resp.put("message", message);
        return resp;
    }

    private String extension(String filename) {
        int idx = filename.lastIndexOf('.');
        if (idx < 0 || idx == filename.length() - 1) {
            return "";
        }
        return filename.substring(idx + 1).toLowerCase(Locale.ROOT);
    }

    private String buildUrl(HttpServletRequest request, String path) {
        // 返回站内绝对路径，避免域名/端口变化导致历史内容失效
        String contextPath = request.getContextPath();
        if (contextPath == null) {
            contextPath = "";
        }
        return contextPath + path;
    }
}
