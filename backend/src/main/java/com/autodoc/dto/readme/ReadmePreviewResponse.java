package com.autodoc.dto.readme;

import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReadmePreviewResponse {
    
    /**
     * README ID
     */
    private Long readmeId;
    
    /**
     * Project ID
     */
    private Long projectId;
    
    /**
     * Title
     */
    private String title;
    
    /**
     * Rendered HTML for preview
     */
    private String htmlContent;
    
    /**
     * Table of contents extracted from README
     */
    private List<TableOfContentsEntry> tableOfContents;
    
    /**
     * Estimated read time in minutes
     */
    private Integer estimatedReadTimeMinutes;
    
    /**
     * Word count
     */
    private Integer wordCount;
    
    /**
     * Code blocks information
     */
    private CodeBlocksInfo codeBlocksInfo;
    
    @Data
    @Builder
    public static class TableOfContentsEntry {
        private String level; // "1", "2", "3" for #, ##, ###
        private String text;
        private String anchor; // For navigation
    }
    
    @Data
    @Builder
    public static class CodeBlocksInfo {
        private Integer totalCount;
        private java.util.Map<String, Integer> byLanguage; // language -> count
    }
}
