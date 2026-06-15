package com.smartcosmetic.skinai.controller;

import com.smartcosmetic.skinai.dto.AnalysisProgressRequest;
import com.smartcosmetic.skinai.model.SkinAnalysisHistory;
import com.smartcosmetic.skinai.service.ProgressService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/progress")
@CrossOrigin(origins = "*")
public class ProgressController {

    private final ProgressService progressService;

    public ProgressController(ProgressService progressService) {
        this.progressService = progressService;
    }

    @PostMapping("/analysis")
    public ResponseEntity<?> saveAnalysis(@RequestBody AnalysisProgressRequest request) {
        try {
            progressService.saveAnalysis(request);
            return ResponseEntity.ok(Map.of("message", "Progress saved"));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Server error", "message", ex.getMessage()));
        }
    }

    @GetMapping("/summary")
    public ResponseEntity<?> summary(@RequestParam("userId") Long userId) {
        try {
            return ResponseEntity.ok(progressService.getSummary(userId));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Server error", "message", ex.getMessage()));
        }
    }

    @GetMapping("/history")
    public ResponseEntity<?> history(@RequestParam("userId") Long userId) {
        try {
            List<SkinAnalysisHistory> rows = progressService.getRecentHistory(userId);
            List<Map<String, Object>> dto = rows.stream().map(r -> {
                Map<String, Object> row = new HashMap<>();
                row.put("id", r.getId());
                row.put("skinType", r.getSkinType());
                row.put("confidence", r.getConfidence());
                row.put("margin", r.getMargin());
                row.put("createdAt", r.getCreatedAt());
                return row;
            }).collect(Collectors.toList());
            return ResponseEntity.ok(dto);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Server error", "message", ex.getMessage()));
        }
    }
}
