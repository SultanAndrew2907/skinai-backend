package com.smartcosmetic.skinai.service;

import com.smartcosmetic.skinai.dto.AnalysisProgressRequest;
import com.smartcosmetic.skinai.model.AppUser;
import com.smartcosmetic.skinai.model.SkinAnalysisHistory;
import com.smartcosmetic.skinai.repository.AppUserRepository;
import com.smartcosmetic.skinai.repository.SkinAnalysisHistoryRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProgressService {

    private final SkinAnalysisHistoryRepository historyRepository;
    private final AppUserRepository appUserRepository;

    public ProgressService(SkinAnalysisHistoryRepository historyRepository, AppUserRepository appUserRepository) {
        this.historyRepository = historyRepository;
        this.appUserRepository = appUserRepository;
    }

    public void saveAnalysis(AnalysisProgressRequest request) {
        if (request.getUserId() == null) {
            throw new IllegalArgumentException("userId is required.");
        }
        if (request.getSkinType() == null || request.getSkinType().isBlank()) {
            throw new IllegalArgumentException("skinType is required.");
        }
        if (request.getConfidence() == null) {
            throw new IllegalArgumentException("confidence is required.");
        }

        AppUser user = appUserRepository.findById(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        SkinAnalysisHistory row = new SkinAnalysisHistory();
        row.setUser(user);
        row.setSkinType(request.getSkinType().trim().toLowerCase());
        row.setConfidence(request.getConfidence());
        row.setMargin(request.getMargin());
        historyRepository.save(row);
    }

    public Map<String, Object> getSummary(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("userId is required.");
        }
        long total = historyRepository.countByUser_Id(userId);
        SkinAnalysisHistory latest = historyRepository.findTopByUser_IdOrderByCreatedAtDesc(userId);
        List<SkinAnalysisHistory> last7 = historyRepository.findByUser_IdAndCreatedAtAfterOrderByCreatedAtDesc(
                userId, LocalDateTime.now().minusDays(7)
        );

        double avgConfidence = last7.stream()
                .mapToDouble(h -> h.getConfidence() == null ? 0.0 : h.getConfidence())
                .average()
                .orElse(0.0);

        Map<String, Object> out = new HashMap<>();
        out.put("totalAnalyses", total);
        out.put("currentSkinType", latest == null ? null : latest.getSkinType());
        out.put("lastConfidence", latest == null ? null : latest.getConfidence());
        out.put("averageConfidence7d", avgConfidence);
        out.put("analyses7d", last7.size());
        return out;
    }

    public List<SkinAnalysisHistory> getRecentHistory(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("userId is required.");
        }
        return historyRepository.findTop20ByUser_IdOrderByCreatedAtDesc(userId);
    }
}
