package com.example.blog.controller;

import com.example.blog.service.PostService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 阅读数刷新接口：列表页从详情页返回时，用它更新阅读数，无需整页刷新。
 */
@RestController
public class StatsController {

    private final PostService postService;

    public StatsController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping("/api/posts/stats")
    public ResponseEntity<Map<String, Object>> stats() {
        Map<Long, Long> views = new LinkedHashMap<>();
        List<Object[]> rows = postService.viewCounts();
        for (Object[] row : rows) {
            views.put((Long) row[0], (Long) row[1]);
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("totalViews", postService.totalViews());
        body.put("views", views);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(body);
    }
}
