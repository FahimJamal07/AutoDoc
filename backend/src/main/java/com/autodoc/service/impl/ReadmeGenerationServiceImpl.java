package com.autodoc.service.impl;

import com.autodoc.client.OllamaApiClient;
import com.autodoc.config.OllamaConfig;
import com.autodoc.dto.readme.ReadmeGenerationRequest;
import com.autodoc.dto.readme.ReadmeGenerationResponse;
import com.autodoc.entity.GenerationHistory;
import com.autodoc.entity.ReadmeTemplate;
import com.autodoc.exception.LlmApiException;
import com.autodoc.repository.GenerationHistoryRepository;
import com.autodoc.repository.ReadmeTemplateRepository;
import com.autodoc.repository.ReadmeRepository;
import com.autodoc.service.ReadmeGenerationService;
import com.autodoc.util.PromptBuilder;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReadmeGenerationServiceImpl implements ReadmeGenerationService {

    private final OllamaApiClient ollamaClient;
    private final OllamaConfig ollamaConfig;
    private final PromptBuilder promptBuilder;
    private final GenerationHistoryRepository generationHistoryRepository;
    private final ReadmeRepository readmeRepository;
    private final ReadmeTemplateRepository templateRepository;

    // Simple in-memory cache with TTL
    private final ConcurrentHashMap<String, CacheEntry> cache = new ConcurrentHashMap<>();

    private static final Pattern HEADING_PATTERN = Pattern.compile("^#+\\s+(.+)$", Pattern.MULTILINE);

    /**
     * Cache entry with TTL
     */
    private static class CacheEntry {
        ReadmeGenerationResponse response;
        long expiresAt;

        CacheEntry(ReadmeGenerationResponse response, long ttlMinutes) {
            this.response = response;
            this.expiresAt = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(ttlMinutes);
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expiresAt;
        }
    }

    @Override
    @Transactional
    public ReadmeGenerationResponse generateReadme(ReadmeGenerationRequest request) {
        log.info("Generating README for project: {}", request.getProjectId());
        long startTime = System.currentTimeMillis();

        try {
            // Check cache if not forcing regenerate
            if (!request.getForceRegenerate()) {
                ReadmeGenerationResponse cached = getCachedReadme(request.getProjectId());
                if (cached != null) {
                    log.info("Returning cached README for project: {}", request.getProjectId());
                    cached.setFromCache(true);
                    return cached;
                }
            }

            // Build prompt
            String prompt = buildGenerationPrompt(request);
            log.debug("Generated prompt length: {} characters", prompt.length());

            // Call Ollama with retry logic
            String generatedContent = callOllamaWithRetry(prompt);

            if (generatedContent == null || generatedContent.isEmpty()) {
                throw new LlmApiException("Ollama returned empty response");
            }

            long generationTimeMs = System.currentTimeMillis() - startTime;

            // Extract sections from generated content
            List<String> sections = extractSections(generatedContent);

            // Build response
            ReadmeGenerationResponse response = ReadmeGenerationResponse.builder()
                .readmeContent(generatedContent)
                .projectId(request.getProjectId())
                .status("SUCCESS")
                .generationTimeMs(generationTimeMs)
                .model(ollamaConfig.getModel())
                .fromCache(false)
                .generatedAt(Instant.now())
                .sections(sections)
                .build();

            // Cache the result
            if (ollamaConfig.getCacheEnabled()) {
                cacheReadme(request.getProjectId(), response);
            }

            // Store in database (non-blocking)
            storeGenerationHistory(request, response);

            log.info("README generated successfully for project: {} in {} ms", 
                request.getProjectId(), generationTimeMs);

            return response;

        } catch (LlmApiException e) {
            log.error("LLM API error during README generation: {}", e.getMessage(), e);
            return ReadmeGenerationResponse.builder()
                .projectId(request.getProjectId())
                .status("FAILED")
                .model(ollamaConfig.getModel())
                .generationTimeMs(System.currentTimeMillis() - startTime)
                .generatedAt(Instant.now())
                .errorMessage(e.getMessage())
                .fromCache(false)
                .build();

        } catch (Exception e) {
            log.error("Unexpected error during README generation: {}", e.getMessage(), e);
            return ReadmeGenerationResponse.builder()
                .projectId(request.getProjectId())
                .status("FAILED")
                .model(ollamaConfig.getModel())
                .generationTimeMs(System.currentTimeMillis() - startTime)
                .generatedAt(Instant.now())
                .errorMessage("Unexpected error: " + e.getMessage())
                .fromCache(false)
                .build();
        }
    }

    @Override
    public CompletableFuture<ReadmeGenerationResponse> generateReadmeAsync(ReadmeGenerationRequest request) {
        log.info("Starting async README generation for project: {}", request.getProjectId());
        return CompletableFuture.supplyAsync(() -> generateReadme(request));
    }

    @Override
    public String generateSection(String projectId, String section, String projectInfo, String language) {
        log.info("Generating section '{}' for project: {}", section, projectId);

        try {
            String prompt = promptBuilder.buildSectionPrompt(projectId, section, projectInfo, language);
            return callOllamaWithRetry(prompt);
        } catch (Exception e) {
            log.error("Error generating section '{}': {}", section, e.getMessage(), e);
            throw new LlmApiException("Failed to generate section: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean validateReadmeQuality(String readme) {
        if (readme == null || readme.isEmpty()) {
            log.warn("README is empty");
            return false;
        }

        // Minimum length check (at least 500 characters)
        if (readme.length() < 500) {
            log.warn("README too short: {} characters", readme.length());
            return false;
        }

        // Check for required sections
        List<String> requiredSections = Arrays.asList("##", "###");
        boolean hasHeadings = requiredSections.stream()
            .anyMatch(readme::contains);

        if (!hasHeadings) {
            log.warn("README has no markdown headings");
            return false;
        }

        // Check for code blocks (optional but improved quality indicator)
        boolean hasCodeBlocks = readme.contains("```");

        log.info("README quality validation: length={}, hasHeadings={}, hasCodeBlocks={}",
            readme.length(), hasHeadings, hasCodeBlocks);

        return true;
    }

    @Override
    public ReadmeGenerationResponse getCachedReadme(Long projectId) {
        if (!ollamaConfig.getCacheEnabled()) {
            return null;
        }

        String cacheKey = "readme_" + projectId;
        CacheEntry entry = cache.get(cacheKey);

        if (entry != null) {
            if (entry.isExpired()) {
                cache.remove(cacheKey);
                return null;
            }
            log.debug("Cache hit for project: {}", projectId);
            return entry.response;
        }

        return null;
    }

    @Override
    public void clearCache(Long projectId) {
        String cacheKey = "readme_" + projectId;
        cache.remove(cacheKey);
        log.info("Cleared cache for project: {}", projectId);
    }

    @Override
    public void clearAllCache() {
        cache.clear();
        log.info("Cleared all README cache");
    }

    /**
     * Call Ollama API with retry logic and exponential backoff.
     */
    private String callOllamaWithRetry(String prompt) throws LlmApiException {
        int retries = 0;
        long delayMs = ollamaConfig.getRetryDelayMs();

        while (retries <= ollamaConfig.getMaxRetries()) {
            try {
                log.debug("Calling Ollama (attempt {}/{})", retries + 1, ollamaConfig.getMaxRetries() + 1);
                String response = ollamaClient.generate(prompt);

                if (response != null && !response.isEmpty()) {
                    log.info("Ollama request succeeded");
                    return response;
                }

                retries++;
                if (retries <= ollamaConfig.getMaxRetries()) {
                    log.warn("Empty response from Ollama, retrying in {} ms", delayMs);
                    Thread.sleep(delayMs);
                    delayMs *= 2; // Exponential backoff
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new LlmApiException("Interrupted while calling Ollama", e);

            } catch (LlmApiException e) {
                retries++;
                if (retries <= ollamaConfig.getMaxRetries()) {
                    log.warn("Ollama request failed (attempt {}/{}), retrying in {} ms: {}",
                        retries, ollamaConfig.getMaxRetries() + 1, delayMs, e.getMessage());
                    try {
                        Thread.sleep(delayMs);
                        delayMs *= 2;
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw e;
                    }
                } else {
                    log.error("Max retries reached for Ollama request");
                    throw e;
                }
            }
        }

        throw new LlmApiException("Failed to get valid response from Ollama after " 
            + ollamaConfig.getMaxRetries() + " retries");
    }

    /**
     * Build comprehensive prompt for README generation.
     */
    private String buildGenerationPrompt(ReadmeGenerationRequest request) {
        try {
            String templateInstructions = "";
            if (request.getTemplateId() != null) {
                ReadmeTemplate selectedTemplate = templateRepository.findById(request.getTemplateId()).orElse(null);
                if (selectedTemplate != null) {
                    templateInstructions = "\n\nUse this custom template structure as guidance:\n" + selectedTemplate.getTemplateMarkdown();
                }
            }

            String includeSections = "";
            if (request.getIncludedSections() != null && !request.getIncludedSections().isEmpty()) {
                includeSections = "\n\nOnly include these sections: " + String.join(", ", request.getIncludedSections());
            }

            // Convert JSON file tree to FileTreeNode if provided
            // For now, use String directly in prompt building
            String basePrompt = promptBuilder.buildReadmePrompt(
                request.getProjectName(),
                request.getProjectDescription(),
                request.getPrimaryLanguage(),
                null, // FileTreeNode - would need JSON parsing
                request.getKeyFilesContent(),
                request.getTemplate(),
                request.getTone()
            );
            return basePrompt + templateInstructions + includeSections;
        } catch (Exception e) {
            log.error("Error building generation prompt: {}", e.getMessage(), e);
            // Fallback to simple prompt
            return "Generate a professional README.md for a " + request.getPrimaryLanguage() 
                + " project named '" + request.getProjectName() + "'.\n\n"
                + "Key Files Content:\n" + request.getKeyFilesContent();
        }
    }

    /**
     * Extract section headings from generated README.
     */
    private List<String> extractSections(String readme) {
        List<String> sections = Arrays.asList();
        try {
            Matcher matcher = HEADING_PATTERN.matcher(readme);
            sections = matcher.results()
                .map(m -> m.group(1))
                .collect(Collectors.toList());
            log.debug("Extracted {} sections from README", sections.size());
        } catch (Exception e) {
            log.warn("Error extracting sections: {}", e.getMessage());
        }
        return sections;
    }

    /**
     * Cache a generated README with TTL.
     */
    private void cacheReadme(Long projectId, ReadmeGenerationResponse response) {
        String cacheKey = "readme_" + projectId;
        cache.put(cacheKey, new CacheEntry(response, ollamaConfig.getCacheTtlMinutes()));
        log.debug("Cached README for project: {} with TTL: {} minutes", 
            projectId, ollamaConfig.getCacheTtlMinutes());
    }

    /**
     * Store generation history in database.
     */
    @Transactional
    private void storeGenerationHistory(ReadmeGenerationRequest request, ReadmeGenerationResponse response) {
        try {
            if ("SUCCESS".equals(response.getStatus())) {
                GenerationHistory history = new GenerationHistory();
                history.setStatus(com.autodoc.entity.GenerationStatus.COMPLETED);
                history.setGeneratedContent(response.getReadmeContent());
                history.setTokensUsed(response.getTokensUsed() != null ? response.getTokensUsed() : 0);
                history.setModel(response.getModel());
                history.setTemplate(request.getTemplate().toString());
                history.setTone(request.getTone().toString());
                history.setGenerationTimeMs(response.getGenerationTimeMs());

                generationHistoryRepository.save(history);
                log.debug("Stored generation history for project: {}", request.getProjectId());
            }
        } catch (Exception e) {
            log.warn("Failed to store generation history: {}", e.getMessage());
            // Don't fail the entire operation if history storage fails
        }
    }
}
