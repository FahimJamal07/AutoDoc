package com.autodoc.dto.readme;

import java.time.Instant;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReadmeGenerationResponse {
    
    /**
     * Generated README markdown content
     */
    private String readmeContent;
    
    /**
     * Project ID this README was generated for
     */
    private Long projectId;
    
    /**
     * Generation status
     */
    private String status; // SUCCESS, FAILED, PARTIAL
    
    /**
     * Number of tokens used for generation
     */
    private Integer tokensUsed;
    
    /**
     * Generation time in milliseconds
     */
    private Long generationTimeMs;
    
    /**
     * Model used for generation
     */
    private String model;
    
    /**
     * Whether result was retrieved from cache
     */
    private Boolean fromCache;
    
    /**
     * Timestamp of generation
     */
    private Instant generatedAt;
    
    /**
     * Error message if generation failed
     */
    private String errorMessage;
    
    /**
     * Numbered list of sections found in generated README
     */
    private java.util.List<String> sections;
}
