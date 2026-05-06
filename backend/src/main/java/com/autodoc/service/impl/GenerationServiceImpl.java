package com.autodoc.service.impl;

import com.autodoc.dto.generation.GenerationHistoryResponse;
import com.autodoc.repository.GenerationHistoryRepository;
import com.autodoc.service.GenerationService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GenerationServiceImpl implements GenerationService {

    private final GenerationHistoryRepository generationHistoryRepository;

    @Override
    public List<GenerationHistoryResponse> historyForReadme(Long readmeId, Long userId) {
        return generationHistoryRepository.findByReadmeDocument_IdAndDeletedAtIsNullOrderByStartedAtDesc(readmeId).stream()
            .filter(history -> history.getReadmeDocument().getProject().getOwner().getId().equals(userId))
            .map(history -> new GenerationHistoryResponse(
                history.getId(),
                history.getReadmeDocument().getId(),
                history.getStatus(),
                history.getModelName(),
                history.getStartedAt(),
                history.getCompletedAt(),
                history.getErrorMessage()
            ))
            .toList();
    }
}
