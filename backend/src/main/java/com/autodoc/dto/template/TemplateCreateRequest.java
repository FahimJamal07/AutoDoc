package com.autodoc.dto.template;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TemplateCreateRequest(
    @NotBlank @Size(max = 120) String templateKey,
    @NotBlank @Size(max = 120) String name,
    @Size(max = 600) String description,
    @Size(max = 40) String defaultTone,
    List<String> sections,
    @NotBlank String templateMarkdown
) {
}
