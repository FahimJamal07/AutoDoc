package com.autodoc.dto.generation;

import com.autodoc.entity.enums.GenerationStatus;
import java.time.Instant;

public record GenerationHistoryResponse(
    Long id,
    Long readmeId,
    GenerationStatus status,
    String modelName,
    Instant startedAt,
    Instant completedAt,
    String errorMessage
) {
}
