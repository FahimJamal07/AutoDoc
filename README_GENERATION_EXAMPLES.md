# README Generation Service - Examples & Integration Guide

## Quick Start

### 1. Start Ollama
```bash
# Install Ollama from https://ollama.ai
# Then run:
ollama serve

# In another terminal, pull a model:
ollama pull mistral
```

### 2. Start the Auto-Doc Backend
```bash
cd backend
mvn spring-boot:run
```

### 3. Generate First README

```bash
curl -X POST http://localhost:8080/api/readmes/generate \
  -H "Content-Type: application/json" \
  -d '{
    "projectId": 1,
    "projectName": "My Awesome Project",
    "projectDescription": "A Java REST API for real-time analytics",
    "primaryLanguage": "Java",
    "template": "STANDARD",
    "tone": "FORMAL",
    "keyFilesContent": "pom.xml:\n<dependency><groupId>org.springframework.boot</groupId>...",
    "forceRegenerate": false
  }'
```

---

## Integration Examples

### Example 1: Generate README After Upload
**Workflow:** Project uploaded → Files analyzed → README generated

```java
// In ProjectServiceImpl.java
@Override
@Transactional
public FileUploadResponse uploadFiles(Long projectId, MultipartFile file, Long userId) {
    // ... existing upload logic ...
    
    Project project = projectRepository.findByIdActive(projectId).orElseThrow();
    
    // Trigger async README generation
    ReadmeGenerationRequest genRequest = ReadmeGenerationRequest.builder()
        .projectId(projectId)
        .projectName(project.getName())
        .projectDescription(project.getDescription())
        .primaryLanguage(project.getPrimaryLanguage())
        .template(ReadmeTemplate.STANDARD)
        .tone(ReadmeTone.FORMAL)
        .keyFilesContent(extractKeyFiles(fileBytes))
        .forceRegenerate(false)
        .build();
    
    readmeGenerationService.generateReadmeAsync(genRequest)
        .thenAccept(response -> {
            if ("SUCCESS".equals(response.getStatus())) {
                log.info("README generated successfully for project: {}", projectId);
                // Save generated README to database
            }
        })
        .exceptionally(ex -> {
            log.error("Failed to generate README: {}", ex.getMessage());
            return null;
        });
    
    return new FileUploadResponse(projectId, fileCount, language, "Files uploaded, README generation in progress...");
}
```

### Example 2: Custom Template Selection
**Allow users to choose README template**

```java
@PostMapping("/projects/{projectId}/generate-readme")
public ResponseEntity<CompletableFuture<ReadmeGenerationResponse>> generateWithTemplate(
    @PathVariable Long projectId,
    @RequestParam ReadmeTemplate template,
    @RequestParam ReadmeTone tone) {
    
    Project project = projectRepository.findByIdActive(projectId)
        .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
    
    ReadmeGenerationRequest request = ReadmeGenerationRequest.builder()
        .projectId(projectId)
        .projectName(project.getName())
        .projectDescription(project.getDescription())
        .primaryLanguage(project.getPrimaryLanguage())
        .template(template)
        .tone(tone)
        .forceRegenerate(true)  // User explicitly requested, force regeneration
        .build();
    
    CompletableFuture<ReadmeGenerationResponse> future = 
        readmeGenerationService.generateReadmeAsync(request);
    
    return ResponseEntity.accepted().body(future);
}
```

### Example 3: Section-by-Section Generation
**Generate individual sections for manual customization**

```java
@PostMapping("/projects/{projectId}/generate-section")
public ResponseEntity<String> generateReadmeSection(
    @PathVariable Long projectId,
    @RequestParam String section) {
    
    Project project = projectRepository.findByIdActive(projectId)
        .orElseThrow();
    
    String projectInfo = String.format(
        "%s is a %s project. Description: %s",
        project.getName(),
        project.getPrimaryLanguage(),
        project.getDescription()
    );
    
    try {
        String sectionContent = readmeGenerationService.generateSection(
            projectId.toString(),
            section,
            projectInfo,
            project.getPrimaryLanguage()
        );
        
        return ResponseEntity.ok(sectionContent);
    } catch (LlmApiException e) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
            .body("Error generating section: " + e.getMessage());
    }
}
```

### Example 4: README Regeneration with Different Settings
**Regenerate to match user preferences**

```java
@PostMapping("/projects/{projectId}/regenerate-readme")
public ResponseEntity<CompletableFuture<ReadmeGenerationResponse>> regenerateWithNewSettings(
    @PathVariable Long projectId,
    @RequestBody ReadmeRegenerationRequest request) {
    
    Project project = projectRepository.findByIdActive(projectId)
        .orElseThrow();
    
    ReadmeGenerationRequest genRequest = ReadmeGenerationRequest.builder()
        .projectId(projectId)
        .projectName(project.getName())
        .projectDescription(request.getCustomDescription() != null 
            ? request.getCustomDescription() 
            : project.getDescription())
        .primaryLanguage(project.getPrimaryLanguage())
        .template(request.getTemplate())
        .tone(request.getTone())
        .customInstructions(request.getCustomInstructions())
        .forceRegenerate(true)  // Force new generation
        .build();
    
    return ResponseEntity.accepted()
        .body(readmeGenerationService.generateReadmeAsync(genRequest));
}
```

---

## Prompt Engineering Examples

### Example 1: Building Rich Context
```java
public String buildDetailedProjectContext(Project project, FileTreeNode fileTree) {
    StringBuilder context = new StringBuilder();
    
    context.append("Project: ").append(project.getName()).append("\n");
    context.append("Language: ").append(project.getPrimaryLanguage()).append("\n");
    context.append("Files: ").append(project.getFileCount()).append("\n\n");
    
    context.append("File Structure:\n");
    context.append(formatFileTree(fileTree, 0));
    
    context.append("\nKey Files:\n");
    if (isJavaProject(project)) {
        context.append("- pom.xml: Build configuration\n");
        context.append("- src/main/java: Application code\n");
    }
    
    return context.toString();
}
```

### Example 2: Dynamic Prompt Based on Project Type
```java
public String buildProjectTypeSpecificPrompt(String language, FileTreeNode tree) {
    return switch(language.toLowerCase()) {
        case "java" -> buildJavaREADMEPrompt(tree);
        case "python" -> buildPythonREADMEPrompt(tree);
        case "javascript", "typescript" -> buildJSREADMEPrompt(tree);
        case "go" -> buildGoREADMEPrompt(tree);
        default -> buildGenericREADMEPrompt(tree);
    };
}

private String buildJavaREADMEPrompt(FileTreeNode tree) {
    return """
        Generate a professional README for a Java project.
        
        Include:
        - Overview of the Java application
        - Prerequisites (Java version, Maven/Gradle)
        - Build instructions
        - Running the application
        - Project structure explanation
        
        Project structure:
        %s
        """.formatted(formatFileTree(tree, 0));
}
```

---

## Error Handling Examples

### Example 1: Graceful Fallback
```java
public ReadmeGenerationResponse generateReadmeWithFallback(ReadmeGenerationRequest request) {
    try {
        return readmeGenerationService.generateReadme(request);
    } catch (LlmApiException e) {
        log.error("LLM generation failed: {}", e.getMessage());
        
        // Fallback to template-based README
        String fallbackReadme = generateTemplateREADME(request);
        
        return ReadmeGenerationResponse.builder()
            .readmeContent(fallbackReadme)
            .projectId(request.getProjectId())
            .status("PARTIAL")
            .errorMessage("Generated from template. LLM service unavailable.")
            .generatedAt(Instant.now())
            .build();
    }
}
```

### Example 2: Retry with Different Model
```java
public String generateReadmeWithModelFallback(String prompt) {
    String[] models = {"mistral", "neural-chat", "llama2"};
    
    for (String model : models) {
        try {
            log.info("Attempting generation with model: {}", model);
            OllamaApiClient client = new OllamaApiClient(ollamaConfig, objectMapper);
            return client.generate(prompt, model);
        } catch (LlmApiException e) {
            log.warn("Model {} failed: {}", model, e.getMessage());
        }
    }
    
    throw new LlmApiException("All model attempts failed");
}
```

---

## Monitoring & Observability

### Metrics Collection
```java
@Component
public class ReadmeGenerationMetrics {
    private final MeterRegistry meterRegistry;
    
    public void recordGeneration(ReadmeGenerationResponse response) {
        meterRegistry.timer("readme.generation.time")
            .record(response.getGenerationTimeMs(), TimeUnit.MILLISECONDS);
        
        meterRegistry.counter("readme.generation.status", 
            "status", response.getStatus()).increment();
        
        if (response.getFromCache()) {
            meterRegistry.counter("readme.generation.cache_hits").increment();
        }
    }
}
```

### Logging & Tracing
```java
@Slf4j
@Service
public class ReadmeGenerationServiceImpl implements ReadmeGenerationService {
    
    @Override
    public ReadmeGenerationResponse generateReadme(ReadmeGenerationRequest request) {
        MDC.put("projectId", request.getProjectId().toString());
        MDC.put("template", request.getTemplate().toString());
        MDC.put("tone", request.getTone().toString());
        
        try {
            log.info("Starting README generation for project: {}", request.getProjectId());
            // Generation logic...
            log.info("README generation completed successfully");
            return response;
        } finally {
            MDC.clear();
        }
    }
}
```

---

## Performance Optimization

### Example 1: Parallel Section Generation
**Generate multiple sections in parallel for better performance**

```java
public List<String> generateREADMESections(Long projectId, String projectInfo, String language) {
    List<String> sections = Arrays.asList(
        "Overview",
        "Getting Started", 
        "API Reference",
        "Contributing"
    );
    
    return sections.parallelStream()
        .map(section -> {
            try {
                return readmeGenerationService.generateSection(
                    projectId.toString(), 
                    section,
                    projectInfo,
                    language
                );
            } catch (Exception e) {
                log.warn("Failed to generate section {}: {}", section, e.getMessage());
                return "Unable to generate " + section + " section.";
            }
        })
        .collect(Collectors.toList());
}
```

### Example 2: Smart Caching Strategy
```java
public ReadmeGenerationResponse getOrGenerateREADME(Long projectId, boolean forceRefresh) {
    if (!forceRefresh) {
        // Try cache first
        ReadmeGenerationResponse cached = readmeGenerationService.getCachedReadme(projectId);
        if (cached != null) {
            log.info("Returning cached README for project: {}", projectId);
            return cached;
        }
    }
    
    // Generate and cache
    ReadmeGenerationRequest request = buildRequestForProject(projectId);
    ReadmeGenerationResponse response = readmeGenerationService.generateReadme(request);
    
    // Warm cache for related projects
    warmCacheForRelatedProjects(projectId);
    
    return response;
}
```

---

## Testing Examples

### Example 1: Unit Test with Mock
```java
@ExtendWith(MockitoExtension.class)
class ReadmeGenerationServiceTest {
    
    @Mock private OllamaApiClient ollamaClient;
    @Mock private GenerationHistoryRepository historyRepo;
    @InjectMocks private ReadmeGenerationServiceImpl service;
    
    @Test
    void testGenerateREADMESuccess() {
        ReadmeGenerationRequest request = ReadmeGenerationRequest.builder()
            .projectId(1L)
            .projectName("Test Project")
            .primaryLanguage("Java")
            .build();
        
        when(ollamaClient.generate(any()))
            .thenReturn("# Test Project\n\nDescription...");
        
        ReadmeGenerationResponse response = service.generateReadme(request);
        
        assertEquals("SUCCESS", response.getStatus());
        assertNotNull(response.getReadmeContent());
    }
}
```

### Example 2: Integration Test
```java
@SpringBootTest
class ReadmeGenerationIntegrationTest {
    
    @Autowired private ReadmeGenerationService service;
    @Autowired private OllamaApiClient client;
    
    @Test
    @EnabledIfEnvironmentVariable(named = "OLLAMA_AVAILABLE", matches = "true")
    void testEndToEndGeneration() {
        ReadmeGenerationRequest request = ReadmeGenerationRequest.builder()
            .projectId(1L)
            .projectName("Integration Test Project")
            .primaryLanguage("Java")
            .template(ReadmeTemplate.STANDARD)
            .tone(ReadmeTone.FORMAL)
            .build();
        
        ReadmeGenerationResponse response = service.generateReadme(request);
        
        assertEquals("SUCCESS", response.getStatus());
        assertTrue(response.getReadmeContent().contains("#"));
    }
}
```

---

## Deployment Considerations

### Docker Compose Example
```yaml
version: '3.8'
services:
  ollama:
    image: ollama/ollama:latest
    ports:
      - "11434:11434"
    volumes:
      - ollama-data:/root/.ollama
    environment:
      - OLLAMA_HOST=0.0.0.0:11434
  
  backend:
    build: ./backend
    ports:
      - "8080:8080"
    environment:
      - OLLAMA_BASE_URL=http://ollama:11434
      - OLLAMA_MODEL=mistral
      - SPRING_PROFILES_ACTIVE=prod
    depends_on:
      - ollama
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/api/readmes/health/ollama"]
      interval: 30s
      timeout: 10s
      retries: 3

volumes:
  ollama-data:
```

### Kubernetes Deployment
```yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: ollama-config
data:
  OLLAMA_MODEL: mistral
  OLLAMA_TEMPERATURE: "0.6"
  OLLAMA_MAX_TOKENS: "3000"
---
apiVersion: v1
kind: Service
metadata:
  name: ollama-service
spec:
  ports:
    - port: 11434
  selector:
    app: ollama
---
apiVersion: apps/v1
kind: Deployment
metadata:
  name: auto-doc-backend
spec:
  replicas: 3
  selector:
    matchLabels:
      app: auto-doc-backend
  template:
    metadata:
      labels:
        app: auto-doc-backend
    spec:
      containers:
      - name: backend
        image: auto-doc:latest
        env:
        - name: OLLAMA_BASE_URL
          value: "http://ollama-service:11434"
        envFrom:
        - configMapRef:
            name: ollama-config
        ports:
        - containerPort: 8080
```

---

## Production Checklist

- [ ] Ollama running and accessible
- [ ] Model downloaded and validated
- [ ] Application configuration set correctly
- [ ] Caching enabled for performance
- [ ] Error handling tested
- [ ] Monitoring and logging configured
- [ ] Rate limiting implemented
- [ ] Authentication/Authorization in place
- [ ] Database backups configured
- [ ] Load balancing configured

---

## Support & Troubleshooting

See [README_GENERATION_SERVICE.md](README_GENERATION_SERVICE.md) for:
- Troubleshooting guide
- Performance tuning
- Security considerations
- Model recommendations
- Dependencies

---

Generated as part of Auto-Doc Phase 3.2: README Generation Service
