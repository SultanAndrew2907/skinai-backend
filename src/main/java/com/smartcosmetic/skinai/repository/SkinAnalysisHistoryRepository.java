package com.smartcosmetic.skinai.repository;

import com.smartcosmetic.skinai.model.SkinAnalysisHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface SkinAnalysisHistoryRepository extends JpaRepository<SkinAnalysisHistory, Long> {
    long countByUser_Id(Long userId);

    SkinAnalysisHistory findTopByUser_IdOrderByCreatedAtDesc(Long userId);

    List<SkinAnalysisHistory> findTop20ByUser_IdOrderByCreatedAtDesc(Long userId);

    List<SkinAnalysisHistory> findByUser_IdAndCreatedAtAfterOrderByCreatedAtDesc(Long userId, LocalDateTime after);
}
