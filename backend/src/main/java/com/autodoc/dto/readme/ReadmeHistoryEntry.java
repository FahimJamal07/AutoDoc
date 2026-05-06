package com.autodoc.dto.readme;

import java.time.Instant;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReadmeHistoryEntry {
    
    /**
     * Generation history entry ID
     */
    private Long historyId;
    
    /**
     * README version number
     */
    private Integer readmeVersion;
    
    /**
     * Status of generation (COMPLETED, FAILED, IN_PROGRESS)
     */
    private String status;
    
    /**
     * Model used for generation
     */
    private String model;
    
    /**
     * Template used
     */
    private String template;
    
    /**
     * Tone used
     */
    private String tone;
    
    /**
     * When this version was generated
     */
    private Instant generatedAt;
    
    /**
     * Tokens used for generation
     */
    private Integer tokensUsed;
    
    /**
     * Generation time in milliseconds
     */
    private Long generationTimeMs;
    
    /**
     * Error message if failed
     */
    private String errorMessage;
}
