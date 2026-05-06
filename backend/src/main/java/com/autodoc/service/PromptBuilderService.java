package com.autodoc.service;

import com.autodoc.entity.Project;

public interface PromptBuilderService {
    String buildPrompt(Project project);
}
