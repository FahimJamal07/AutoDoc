package com.autodoc.service;

import com.autodoc.dto.generation.GenerationHistoryResponse;
import java.util.List;

public interface GenerationService {
    List<GenerationHistoryResponse> historyForReadme(Long readmeId, Long userId);
}
