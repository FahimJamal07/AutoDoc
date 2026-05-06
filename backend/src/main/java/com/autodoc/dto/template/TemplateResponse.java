package com.autodoc.dto.template;

import java.time.Instant;
import java.util.List;

public record TemplateResponse(
    Long id,
    String templateKey,
    String name,
    String description,
    boolean builtIn,
    Integer versionNumber,
    String defaultTone,
    List<String> sections,
    String templateMarkdown,
    Long ownerId,
    Instant createdAt,
    Instant updatedAt
) {
}
