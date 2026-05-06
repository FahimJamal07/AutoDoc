package com.autodoc.repository;

import com.autodoc.entity.GenerationHistory;
import com.autodoc.entity.enums.GenerationStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface GenerationHistoryRepository extends JpaRepository<GenerationHistory, Long> {
    List<GenerationHistory> findByReadmeDocument_IdAndDeletedAtIsNullOrderByStartedAtDesc(Long readmeId);

    List<GenerationHistory> findByTriggeredBy_IdAndStatusAndDeletedAtIsNullOrderByStartedAtDesc(Long userId, GenerationStatus status);

    Page<GenerationHistory> findByReadmeDocument_IdAndDeletedAtIsNullOrderByStartedAtDesc(Long readmeId, Pageable pageable);
}
