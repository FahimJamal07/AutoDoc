package com.autodoc.client;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OllamaRequest {
    
    /**
     * Model name to use
     */
    private String model;
    
    /**
     * The prompt to generate from
     */
    private String prompt;
    
    /**
     * Temperature for sampling (0.0 - 1.0)
     */
    private Float temperature;
    
    /**
     * Top P for nucleus sampling
     */
    @JsonProperty("top_p")
    private Float topP;
    
    /**
     * Repeat penalty to discourage repetition
     */
    @JsonProperty("repeat_penalty")
    private Float repeatPenalty;
    
    /**
     * Number of tokens to predict
     */
    @JsonProperty("num_predict")
    private Integer numPredict;
    
    /**
     * Whether to stream the response
     * Default: false for our implementation (we handle streaming manually)
     */
    private Boolean stream = false;
    
    /**
     * Context tokens from previous requests (for conversation continuity)
     */
    private java.util.List<Integer> context;
}
