package com.autodoc.dto.readme;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReadmeGenerationRequest {
    
    /**
     * Project ID to generate README for
     */
    @NotNull(message = "Project ID is required")
    private Long projectId;
    
    /**
     * Project name
     */
    @NotBlank(message = "Project name is required")
    private String projectName;
    
    /**
     * Project description (optional)
     */
    private String projectDescription;
    
    /**
     * Primary programming language
     */
    @NotBlank(message = "Primary language is required")
    private String primaryLanguage;
    
    /**
     * README template to use
     * Default: STANDARD
     */
    @Builder.Default
    private ReadmeTemplate template = ReadmeTemplate.STANDARD;
    
    /**
     * Writing tone for README
     * Default: FORMAL
     */
    @Builder.Default
    private ReadmeTone tone = ReadmeTone.FORMAL;
    
    /**
     * JSON string containing file tree structure
     */
    private String fileTreeJson;
    
    /**
     * Contents of key configuration files (package.json, pom.xml, etc.)
     */
    private String keyFilesContent;
    
    /**
     * Additional customization instructions
     */
    private String customInstructions;
    
    /**
     * Whether to regenerate even if cached version exists
     * Default: false
     */
    @Builder.Default
    private Boolean forceRegenerate = false;

    /**
     * Optional user-selected template id.
     * Allows custom template-based generation.
     */
    private Long templateId;

    /**
     * Optional subset of sections selected by user.
     */
    private List<String> includedSections;
}
