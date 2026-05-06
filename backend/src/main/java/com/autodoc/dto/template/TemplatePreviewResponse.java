package com.autodoc.dto.template;

import java.util.List;

public record TemplatePreviewResponse(
    Long templateId,
    String previewMarkdown,
    String tone,
    List<String> sections
) {
}
