package com.autodoc.service;

import java.util.List;

import com.autodoc.dto.template.TemplateCreateRequest;
import com.autodoc.dto.template.TemplatePreviewRequest;
import com.autodoc.dto.template.TemplatePreviewResponse;
import com.autodoc.dto.template.TemplateResponse;
import com.autodoc.dto.template.TemplateUpdateRequest;

public interface TemplateService {
    List<TemplateResponse> listVisible(Long userId);
    TemplateResponse getById(Long id, Long userId);
    List<TemplateResponse> listVersions(Long id, Long userId);
    TemplateResponse createCustom(TemplateCreateRequest request, Long userId);
    TemplateResponse createNewVersion(Long id, TemplateUpdateRequest request, Long userId);
    TemplatePreviewResponse preview(TemplatePreviewRequest request, Long userId);
}
