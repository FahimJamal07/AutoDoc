package com.autodoc.client;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class OllamaResponse {
    
    /**
     * The model name
     */
    private String model;
    
    /**
     * Generated text chunk (for streaming)
     */
    private String response;
    
    /**
     * Whether generation is complete
     */
    private Boolean done;
    
    /**
     * Context tokens for continued generation
     */
    private List<Integer> context;
    
    /**
     * Number of tokens evaluated from the prompt
     */
    @JsonProperty("prompt_eval_count")
    private Integer promptEvalCount;
    
    /**
     * Time spent evaluating prompt (nanoseconds)
     */
    @JsonProperty("prompt_eval_duration")
    private Long promptEvalDuration;
    
    /**
     * Number of tokens evaluated (generated)
     */
    @JsonProperty("eval_count")
    private Integer evalCount;
    
    /**
     * Time spent generating response (nanoseconds)
     */
    @JsonProperty("eval_duration")
    private Long evalDuration;
    
    /**
     * Total load duration (nanoseconds)
     */
    @JsonProperty("load_duration")
    private Long loadDuration;
}
