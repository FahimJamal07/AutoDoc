package com.autodoc.dto.readme;

import java.time.Instant;

public record ReadmeResponse(
    Long id,
    Long projectId,
    String title,
    String markdownContent,
    Integer versionNumber,
    Instant updatedAt
) {
}
