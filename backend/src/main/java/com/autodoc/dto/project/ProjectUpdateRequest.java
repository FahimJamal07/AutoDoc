package com.autodoc.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProjectUpdateRequest(
    @NotBlank @Size(max = 160) String name,
    @Size(max = 255) String repoUrl,
    @Size(max = 40) String primaryLanguage,
    @Size(max = 500) String description
) {
}
