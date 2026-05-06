package com.autodoc.dto.readme;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReadmeGenerateRequest(
    @NotNull Long projectId,
    @NotBlank @Size(max = 80) String template,
    @Size(max = 80) String tone,
    Boolean includeBadges
) {
}
