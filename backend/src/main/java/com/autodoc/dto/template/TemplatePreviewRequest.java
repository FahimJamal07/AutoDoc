package com.autodoc.dto.template;

import java.util.List;

import jakarta.validation.constraints.NotNull;

public record TemplatePreviewRequest(
    @NotNull Long templateId,
    String projectName,
    String projectDescription,
    String language,
    String tone,
    List<String> includedSections
) {
}
