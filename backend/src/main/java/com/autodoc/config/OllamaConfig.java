package com.autodoc.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import lombok.Data;

@Data
@Configuration
@ConfigurationProperties(prefix = "ollama")
public class OllamaConfig {

    /**
     * Ollama API base URL
     * Default: http://localhost:11434
     */
    private String baseUrl = "http://localhost:11434";

    /**
     * Model name to use for README generation
     * Popular options: llama2, mistral, neural-chat, dolphin-mixtral
     * Default: mistral
     */
    private String model = "mistral";

    /**
     * Temperature for generation (0.0 - 1.0)
     * Lower values = more deterministic, Higher = more creative
     * Default: 0.7
     */
    private Float temperature = 0.7f;

    /**
     * Maximum tokens for response
     * Default: 4096
     */
    private Integer maxTokens = 4096;

    /**
     * Top P for nucleus sampling (0.0 - 1.0)
     * Default: 0.9
     */
    private Float topP = 0.9f;

    /**
     * Temperature in request (for repeating patterns)
     * Default: 1.0
     */
    private Float repeatPenalty = 1.0f;

    /**
     * API request timeout in seconds
     * Default: 120
     */
    private Integer requestTimeout = 120;

    /**
     * Enable caching of results
     * Default: true
     */
    private Boolean cacheEnabled = true;

    /**
     * Cache TTL in minutes
     * Default: 60
     */
    private Integer cacheTtlMinutes = 60;

    /**
     * Maximum number of retries for failed requests
     * Default: 3
     */
    private Integer maxRetries = 3;

    /**
     * Retry delay in milliseconds
     * Default: 500
     */
    private Long retryDelayMs = 500L;

    public String getModelFullPath() {
        return baseUrl + "/api/generate";
    }
}
