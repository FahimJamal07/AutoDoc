package com.autodoc.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProjectCreateRequest(
    @NotBlank @Size(max = 160) String name,
    @Size(max = 255) String repoUrl,
    @Size(max = 40) String primaryLanguage
) {
}
