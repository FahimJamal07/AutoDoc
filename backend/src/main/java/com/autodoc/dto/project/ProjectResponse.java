package com.autodoc.dto.project;

import java.time.Instant;

public record ProjectResponse(
    Long id,
    String name,
    String repoUrl,
    String primaryLanguage,
    Integer fileCount,
    Instant createdAt,
    Instant updatedAt
) {
}
