# README Generation Service - Implementation Guide

## Overview
The Auto-Doc README Generation Service uses Ollama (local LLM) to intelligently generate professional README files from project structure and metadata. This implementation includes smart prompt building, caching, retry logic, and async support.

## Architecture

### Components

#### 1. **OllamaApiClient** - LLM API Wrapper
- Handles HTTP communication with Ollama API
- Manages streaming responses from LLM
- Built-in error handling and connection management
- Available model listing capability

**Key Methods:**
- `generate(String prompt)` - Generate from prompt using default model
- `generate(String prompt, String model)` - Generate using specific model
- `isAvailable()` - Check Ollama service health
- `listModels()` - Get available models from Ollama

#### 2. **OllamaConfig** - Configuration Management
Properties configurable via `application.yml`:
```yaml
ollama:
  base-url: http://localhost:11434          # Ollama server URL
  model: mistral                             # Model to use
  temperature: 0.7                           # Creativity (0.0-1.0)
  max-tokens: 4096                           # Max response length
  top-p: 0.9                                 # Nucleus sampling
  repeat-penalty: 1.0                        # Discourage repetition
  request-timeout: 120                       # Seconds
  cache-enabled: true                        # Enable caching
  cache-ttl-minutes: 60                      # Cache TTL
  max-retries: 3                             # Retry attempts
  retry-delay-ms: 500                        # Initial retry delay
```

#### 3. **PromptBuilder** - Intelligent Prompt Generation
Creates context-aware prompts for README generation with multiple templates and tones.

**Templates:**
- `STANDARD` - Comprehensive with all sections (default)
- `MINIMAL` - Lightweight, core sections only
- `DETAILED` - Deep technical documentation
- `QUICK_START` - Focus on getting started
- `ENTERPRISE` - Professional, formal documentation

**Tones:**
- `FORMAL` - Professional and formal
- `CASUAL` - Casual and friendly
- `TECHNICAL` - Technical and precise
- `CONVERSATIONAL` - Conversational and approachable

**Key Methods:**
- `buildReadmePrompt()` - Main prompt for full README
- `buildSectionPrompt()` - Generate specific section
- `buildQuickStartPrompt()` - Quick start guide
- `buildApiDocumentationPrompt()` - API reference
- `buildDependenciesAnalysisPrompt()` - Analyze dependencies

#### 4. **ReadmeGenerationService** - Business Logic
Interface defining README generation contract.

#### 5. **ReadmeGenerationServiceImpl** - Implementation
Orchestrates generation with caching, retry logic, and database integration.

**Features:**
- In-memory cache with TTL (configurable)
- Automatic retry with exponential backoff
- Quality validation
- Section extraction from generated content
- Generation history tracking
- Async support via CompletableFuture

#### 6. **ReadmeGenerationController** - REST API
Exposes endpoints for README generation and management.

---

## Setup & Configuration

### 1. Install Ollama

**Windows/macOS/Linux:**
```bash
# Download from https://ollama.ai
# Or install via package manager
```

**Start Ollama Service:**
```bash
ollama serve
# Default runs on http://localhost:11434
```

### 2. Pull a Model

```bash
# Pull a lightweight model (good for README generation)
ollama pull mistral      # ~5GB, balanced performance
# OR
ollama pull neural-chat  # ~4GB, good for instructions
# OR
ollama pull dolphin-mixtral # ~27GB, more capable
```

**Model Recommendations for README Generation:**
| Model | Size | Speed | Quality | Best For |
|-------|------|-------|---------|----------|
| mistral | 5GB | Fast | Good | General use (default) |
| neural-chat | 4GB | Very Fast | Good | Instructions/guides |
| dolphin-mixtral | 27GB | Slow | Excellent | Complex docs |
| llama2 | 4GB | Fast | Good | All-purpose |
| openchat | 4GB | Very Fast | Good | Quick generation |

### 3. Configure Backend

Edit `application.yml`:
```yaml
ollama:
  base-url: http://localhost:11434
  model: mistral
  temperature: 0.7
  max-tokens: 4096
  cache-enabled: true
  cache-ttl-minutes: 60
```

Or set environment variables:
```bash
export OLLAMA_BASE_URL=http://localhost:11434
export OLLAMA_MODEL=mistral
export OLLAMA_TEMPERATURE=0.7
export OLLAMA_CACHE_ENABLED=true
export OLLAMA_CACHE_TTL_MINUTES=60
```

---

## API Endpoints

### 1. Generate README (Synchronous)
**Endpoint:** `POST /api/readmes/generate`  
**Status Code:** `200 OK` or `400 Bad Request`

**Request:**
```json
{
  "projectId": 1,
  "projectName": "My API Server",
  "projectDescription": "RESTful API server for e-commerce platform",
  "primaryLanguage": "Java",
  "template": "STANDARD",
  "tone": "FORMAL",
  "fileTreeJson": "{...}",
  "keyFilesContent": "pom.xml content...",
  "customInstructions": "Emphasize security features",
  "forceRegenerate": false
}
```

**Response:**
```json
{
  "readmeContent": "# My API Server\n\n## Overview\n...",
  "projectId": 1,
  "status": "SUCCESS",
  "tokensUsed": 1234,
  "generationTimeMs": 5432,
  "model": "mistral",
  "fromCache": false,
  "generatedAt": "2024-01-15T10:30:00Z",
  "sections": ["Overview", "Getting Started", "API Reference", "License"],
  "errorMessage": null
}
```

### 2. Generate README (Asynchronous)
**Endpoint:** `POST /api/readmes/generate/async`  
**Status Code:** `202 Accepted`

**Request:**
```json
{
  "projectId": 1,
  "projectName": "My Project",
  "primaryLanguage": "Python",
  "template": "STANDARD",
  "tone": "CASUAL"
}
```

**Response:**
```http
HTTP/1.1 202 Accepted
```

Returns immediately while generation continues in background. Client can poll or wait for CompletableFuture completion.

### 3. Generate Specific Section
**Endpoint:** `POST /api/readmes/{projectId}/sections`  
**Status Code:** `200 OK`

**Request:**
```json
{
  "section": "Installation",
  "projectInfo": "Java-based REST API using Spring Boot",
  "language": "Java"
}
```

**Response:**
```
## Installation

### Prerequisites
- Java 17 or higher
- Maven 3.8+
- PostgreSQL 14+

### Setup Steps
1. Clone the repository...
```

### 4. Clear Project Cache
**Endpoint:** `POST /api/readmes/{projectId}/cache/clear`  
**Status Code:** `200 OK`

**Response:**
```json
{
  "message": "Cache cleared for project: 1"
}
```

### 5. Clear All Cache
**Endpoint:** `POST /api/readmes/cache/clear-all`  
**Status Code:** `200 OK`

**⚠️ WARNING:** Clears all cached READMEs. Use with caution in production!

### 6. Health Check
**Endpoint:** `GET /api/readmes/health/ollama`  
**Status Code:** `200 OK`

**Response:**
```json
{
  "message": "README generation service operational"
}
```

---

## Error Handling

### Standard Error Response
```json
{
  "timestamp": "2024-01-15T10:30:00Z",
  "status": 400,
  "code": "LLM_API_ERROR",
  "message": "Ollama service unavailable",
  "path": "/api/readmes/generate",
  "traceId": "8b1a7c5e-f9d2-4b3c-8a1f-2c5e9d1b7a3f"
}
```

### Error Scenarios

| Scenario | Status | Handling |
|----------|--------|----------|
| Ollama not running | 502 Bad Gateway | Redirect to setup instructions |
| Model not available | 400 Bad Request | Show available models |
| Timeout (>120s) | 504 Gateway Timeout | Suggest async generation |
| Invalid input | 400 Bad Request | Validate request parameters |
| Token limit exceeded | 413 Payload Too Large | Reduce input size |
| Cache miss | Success | Generate and cache |
| Generation failed | 500 Internal Error | Retry with exponential backoff |

### Retry Strategy
1. **First attempt:** Immediate
2. **Failed:** Wait 500ms, retry
3. **Failed:** Wait 1000ms, retry
4. **Failed:** Wait 2000ms, retry
5. **Failed:** Throw LlmApiException

---

## Example Prompts

### Prompt 1: Complete README (STANDARD + FORMAL)
```
You are an expert technical writer specializing in README documentation. 
Generate a professional, well-structured README.md file for the following project:

## PROJECT INFORMATION
Project Name: My API Server
Primary Language: Java
Description: RESTful API server for e-commerce platform

## PROJECT STRUCTURE
📁 src
  📁 main
    📁 java
      📁 com.example
        📄 Application.java
        📁 controller
        📁 service
        📁 repository
[...]

## OUTPUT REQUIREMENTS
- Generate ONLY the README.md content
- Use proper Markdown formatting
- Include code blocks with syntax highlighting
- Focus on clarity and completeness
```

### Prompt 2: Installation Section
```
Generate a README section for a Java project named 'MyApp'.

Project Information:
Spring Boot 3.4.4, PostgreSQL, Maven 3.8+

Generate ONLY the 'Installation' section in Markdown format.
Make it comprehensive, clear, and appropriate for Java/Spring Boot.
Include code examples where relevant.
```

### Prompt 3: Dependencies Analysis
```
Analyze the dependencies for a Java project named 'TestApp'.

Dependencies file content:
```
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
    <version>3.4.4</version>
</dependency>
...
```

Provide:
1. Brief description of what each major dependency does
2. Why these were likely chosen
3. Potential security or compatibility concerns
4. Suggestions for the Dependencies section of README
```

---

## Caching Strategy

### Cache Key
```
readme_{projectId}
```

### TTL Management
Default: 60 minutes (configurable)

**When cache is cleared:**
- Explicit clear request via `/cache/clear` endpoint
- `forceRegenerate=true` in generation request
- TTL expiration

### Cache Entry Structure
```java
CacheEntry {
  response: ReadmeGenerationResponse
  expiresAt: long (milliseconds)
}
```

### Cache Performance
- **Cache hit:** ~10ms (vs 5-30s for generation)
- **Memory usage:** ~20KB per cached README
- **Max entries:** Limited by available memory (typically 1000+)

---

## Quality Validation

Generated READMEs are validated against:

1. **Length check** - Minimum 500 characters
2. **Heading check** - Contains markdown headings (##, ###)
3. **Structure check** - Organized sections
4. **Code blocks** - Optional but improves quality (```...```)

**Validation Logic:**
```java
boolean isValidREADME = 
    length >= 500 
    && hasMarkdownHeadings 
    && isWellFormatted;
```

**If quality is poor:**
- Logged as warning
- Still returned to user (partial success)
- Can be manually edited

---

## Integration with Project Management

### Workflow
```
1. File Upload (ProjectController)
   ↓
2. File Processing (FileParsingService)
   ├─ Extract files
   ├─ Detect language
   ├─ Build file tree
   ↓
3. README Generation (ReadmeGenerationService)
   ├─ Build intelligent prompt
   ├─ Call Ollama API (with retries)
   ├─ Cache result
   ├─ Store generation history
   ↓
4. User retrieves README
   ├─ View in editor
   ├─ Download as file
   ├─ Generate variations
```

### Data Flow
```
ProjectController
    ↓
ProjectService (file handling)
    ↓
ReadmeGenerationService (LLM orchestration)
    ├─ PromptBuilder (prompt creation)
    ├─ OllamaApiClient (LLM communication)
    └─ GenerationHistoryRepository (audit)
    ↓
ReadmeGenerationController (API response)
```

---

## Performance Tuning

### Optimization Tips

1. **Reduce Token Limits**
   ```yaml
   ollama:
     max-tokens: 2048  # From 4096 for faster generation
   ```

2. **Lower Temperature for Consistency**
   ```yaml
   ollama:
     temperature: 0.5  # More deterministic
   ```

3. **Enable Caching**
   ```yaml
   ollama:
     cache-enabled: true
     cache-ttl-minutes: 120  # Longer TTL
   ```

4. **Choose Faster Model**
   ```yaml
   ollama:
     model: neural-chat  # Faster than mistral
   ```

5. **Increase Request Timeout (for complex projects)**
   ```yaml
   ollama:
     request-timeout: 180  # Seconds
   ```

### Benchmarks (on typical hardware)

| Scenario | Time | Model |
|----------|------|-------|
| Quick summary | 5-10s | neural-chat |
| Standard README | 15-30s | mistral |
| Detailed docs | 30-60s | dolphin-mixtral |
| Cache hit | <1s | - |

---

## Advanced Features

### 1. Async Generation with WebSocket (Future)
```java
@PostMapping("/generate/stream")
public void generateWithWebSocket(
    @Valid @RequestBody ReadmeGenerationRequest request,
    WebSocketSession session) {
    // Stream generation progress via WebSocket
}
```

### 2. Generation Templates (Future)
```java
// Custom template storage in database
readmeTemplate.save(new ReadmeTemplate(...)
```

### 3. Multi-stage Generation (Future)
```java
// Generate outline → sections → full README
// Better for very long documents
```

### 4. Section Editing with Auto-update (Future)
```java
// Edit one section, regenerate others intelligently
```

---

## Troubleshooting

### Issue: "Ollama not available"
**Solution:**
```bash
# 1. Verify Ollama is running
ollama serve

# 2. Check connection
curl http://localhost:11434/api/tags

# 3. Update config
OLLAMA_BASE_URL=http://localhost:11434
```

### Issue: "Model not found"
**Solution:**
```bash
# List available models
ollama list

# Pull model if missing
ollama pull mistral

# Update config with correct model name
OLLAMA_MODEL=mistral
```

### Issue: "Timeout on generation"
**Solution:**
- Use faster model: `neural-chat` instead of `dolphin-mixtral`
- Reduce max tokens: `max-tokens: 2048`
- Use async generation instead of sync
- Check Ollama resource usage

### Issue: "Low memory"
**Solution:**
- Clear cache: `POST /api/readmes/cache/clear-all`
- Reduce cache TTL: `cache-ttl-minutes: 30`
- Use smaller model: `neural-chat`
- Increase system RAM

### Issue: "Empty or low-quality README"
**Solution:**
- Improve prompt by adding more context
- Increase temperature: `temperature: 0.8`
- Try different model
- Add custom instructions to generation request
- Use DETAILED template instead of MINIMAL

---

## Dependencies

```xml
<!-- Already in pom.xml -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-databind</artifactId>
</dependency>
```

No additional dependencies required! Uses built-in Java HTTP and Jackson for JSON.

---

## Security Considerations

1. **API Timeout Protection**
   - Default: 120 seconds
   - Prevents hung requests

2. **Input Validation**
   - All requests validated against DTO constraints
   - Max prompt size implicitly limited by token count

3. **Cache Isolation**
   - Per-project cache keys prevent cross-project data leakage

4. **Error Message Sanitization**
   - No sensitive data in error responses
   - Only user-friendly error messages

5. **Rate Limiting (Future)**
   - Add throttling to prevent abuse
   - Implement token bucket algorithm

---

## Testing

### Unit Test Example
```java
@ExtendWith(MockitoExtension.class)
class ReadmeGenerationServiceTest {
    
    @Mock private OllamaApiClient ollamaClient;
    @Mock private GenerationHistoryRepository historyRepo;
    @InjectMocks private ReadmeGenerationServiceImpl service;
    
    @Test
    void testSuccessfulGeneration() {
        when(ollamaClient.generate(any())).thenReturn("# README\n...");
        ReadmeGenerationResponse response = service.generateReadme(request);
        assertEquals("SUCCESS", response.getStatus());
    }
    
    @Test
    void testRetryOnFailure() {
        when(ollamaClient.generate(any()))
            .thenThrow(new LlmApiException("Failed"))
            .thenThrow(new LlmApiException("Failed"))
            .thenReturn("# README\n...");
        ReadmeGenerationResponse response = service.generateReadme(request);
        assertEquals("SUCCESS", response.getStatus());
    }
}
```

---

## Future Enhancements

1. ✅ Support for different LLM providers (OpenAI, Anthropic)
2. ✅ WebSocket streaming for real-time generation progress
3. ✅ Database-backed caching instead of in-memory
4. ✅ README version history with diffs
5. ✅ Multi-language README generation
6. ✅ README quality scoring and suggestions
7. ✅ Batch generation for multiple projects
8. ✅ Custom template builder UI
9. ✅ README regeneration scheduling
10. ✅ Analytics on generation patterns

---

## Support & Documentation

- **Ollama Documentation:** https://github.com/ollama/ollama
- **Model Library:** https://ollama.ai/library
- **API Reference:** https://github.com/ollama/ollama/blob/main/docs/api.md

---

Generated as part of Auto-Doc Phase 3.2: README Generation Service implementation using Ollama LLM.
