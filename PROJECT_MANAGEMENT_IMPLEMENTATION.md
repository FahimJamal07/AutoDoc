# Project Management Module - Implementation Guide

## Overview
Complete REST API implementation for the Auto-Doc Project Management module with file upload, processing, and soft-delete patterns.

## REST API Endpoints

### 1. Create Project
**Endpoint:** `POST /projects`  
**Status Code:** `201 Created`

**Request Body:**
```json
{
  "name": "My API Project",
  "repoUrl": "https://github.com/user/my-api",
  "primaryLanguage": "Java"
}
```

**Response:**
```json
{
  "id": 1,
  "name": "My API Project",
  "repoUrl": "https://github.com/user/my-api",
  "primaryLanguage": "Java",
  "fileCount": 0,
  "createdAt": "2024-01-15T10:30:00Z",
  "updatedAt": "2024-01-15T10:30:00Z"
}
```

---

### 2. List Projects (Paginated)
**Endpoint:** `GET /projects?page=0&size=20&sort=updatedAt,desc`  
**Status Code:** `200 OK`

**Query Parameters:**
- `page` (int, default=0) - Page number (0-indexed)
- `size` (int, default=20) - Page size
- `sort` (string) - Sort criteria (e.g., `updatedAt,desc`)

**Response:**
```json
{
  "content": [
    {
      "id": 1,
      "name": "My API Project",
      "repoUrl": "https://github.com/user/my-api",
      "primaryLanguage": "Java",
      "fileCount": 42,
      "createdAt": "2024-01-15T10:30:00Z",
      "updatedAt": "2024-01-15T10:30:00Z"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20,
    "sort": "updatedAt: DESC",
    "offset": 0,
    "paged": true,
    "unpaged": false
  },
  "totalPages": 1,
  "totalElements": 1,
  "last": true,
  "size": 20,
  "number": 0,
  "sort": [...],
  "numberOfElements": 1,
  "first": true,
  "empty": false
}
```

---

### 3. Get Project Details
**Endpoint:** `GET /projects/{id}`  
**Status Code:** `200 OK`

**Path Parameters:**
- `id` (long) - Project ID

**Response:**
```json
{
  "id": 1,
  "name": "My API Project",
  "repoUrl": "https://github.com/user/my-api",
  "primaryLanguage": "Java",
  "fileCount": 42,
  "createdAt": "2024-01-15T10:30:00Z",
  "updatedAt": "2024-01-15T10:30:00Z"
}
```

**Error Responses:**
- `404 Not Found` - Project doesn't exist or has been deleted
- `403 Forbidden` - User not authorized to access this project

---

### 4. Update Project
**Endpoint:** `PUT /projects/{id}`  
**Status Code:** `200 OK`

**Path Parameters:**
- `id` (long) - Project ID

**Request Body:**
```json
{
  "name": "Updated Project Name",
  "repoUrl": "https://github.com/user/updated-repo",
  "primaryLanguage": "Python",
  "description": "Project description for README generation"
}
```

**Response:**
```json
{
  "id": 1,
  "name": "Updated Project Name",
  "repoUrl": "https://github.com/user/updated-repo",
  "primaryLanguage": "Python",
  "fileCount": 42,
  "createdAt": "2024-01-15T10:30:00Z",
  "updatedAt": "2024-01-15T11:45:00Z"
}
```

**Error Responses:**
- `404 Not Found` - Project doesn't exist
- `403 Forbidden` - Not authorized to update
- `400 Bad Request` - Invalid input

---

### 5. Delete Project (Soft Delete)
**Endpoint:** `DELETE /projects/{id}`  
**Status Code:** `204 No Content`

**Path Parameters:**
- `id` (long) - Project ID

**Response:** Empty body

**Behavior:** Soft-deletes by setting `deletedAt` timestamp. Project is no longer returned in list queries but audit data is preserved.

**Error Responses:**
- `404 Not Found` - Project doesn't exist
- `403 Forbidden` - Not authorized to delete

---

### 6. Upload Files to Project
**Endpoint:** `POST /projects/{id}/upload`  
**Status Code:** `202 Accepted`

**Path Parameters:**
- `id` (long) - Project ID

**Request:**
- Content-Type: `multipart/form-data`
- Parameter name: `file`
- File type: ZIP archive (`.zip`)
- Max size: 50MB

**Example with cURL:**
```bash
curl -X POST http://localhost:8080/projects/1/upload \
  -F "file=@project-files.zip"
```

**Response:**
```json
{
  "projectId": 1,
  "filesExtracted": 42,
  "primaryLanguageDetected": "Java",
  "message": "Files uploaded and processed successfully"
}
```

**Error Responses:**
- `404 Not Found` - Project doesn't exist
- `403 Forbidden` - Not authorized to upload
- `413 Payload Too Large` - File exceeds 50MB limit
- `415 Unsupported Media Type` - Not a ZIP file (check MIME type and extension)
- `400 Bad Request` - File processing failed

---

## Data Models

### ProjectResponse DTO
```java
public record ProjectResponse(
    Long id,
    String name,
    String repoUrl,
    String primaryLanguage,
    Integer fileCount,
    Instant createdAt,
    Instant updatedAt
) {}
```

### ProjectCreateRequest DTO
```java
public record ProjectCreateRequest(
    @NotBlank String name,
    @NotBlank String repoUrl,
    @NotBlank String primaryLanguage
) {}
```

### ProjectUpdateRequest DTO
```java
public record ProjectUpdateRequest(
    @NotBlank String name,
    @NotBlank String repoUrl,
    @NotBlank String primaryLanguage,
    @Size(max = 500) String description
) {}
```

### FileUploadResponse DTO
```java
public record FileUploadResponse(
    Long projectId,
    Integer filesExtracted,
    String primaryLanguageDetected,
    String message
) {}
```

---

## Error Handling

All errors follow the standardized error response format:

```json
{
  "timestamp": "2024-01-15T10:30:00Z",
  "status": 400,
  "code": "UNSUPPORTED_FILE_TYPE",
  "message": "Only .zip files are supported",
  "path": "/projects/1/upload",
  "traceId": "8b1a7c5e-f9d2-4b3c-8a1f-2c5e9d1b7a3f",
  "details": {
    "fileName": "archive.rar",
    "supportedTypes": [".zip"]
  }
}
```

### Error Codes and HTTP Status

| Exception | HTTP Status | Code | Reason |
|-----------|------------|------|--------|
| ResourceNotFoundException | 404 | NOT_FOUND | Project or resource not found |
| UnauthorizedProjectAccessException | 403 | FORBIDDEN | User lacks access permission |
| FileSizeExceededException | 413 | PAYLOAD_TOO_LARGE | File exceeds 50MB limit |
| UnsupportedFileTypeException | 415 | UNSUPPORTED_MEDIA_TYPE | File type not .zip or invalid MIME |
| FileProcessingException | 400 | FILE_PROCESSING_ERROR | Failed to extract/process ZIP |
| Generic Exception | 500 | INTERNAL_SERVER_ERROR | Unexpected server error |

---

## Service Layer Implementation

### ProjectService Interface
```java
ProjectResponse create(ProjectCreateRequest request, Long userId);
List<ProjectResponse> listByUser(Long userId);
Page<ProjectResponse> listByUserPaginated(Long userId, Pageable pageable);
ProjectResponse findById(Long id, Long userId);
ProjectResponse update(Long id, ProjectUpdateRequest request, Long userId);
void delete(Long id, Long userId);
FileUploadResponse uploadFiles(Long projectId, MultipartFile file, Long userId);
List<ProjectResponse> searchByName(String name, Long userId);
```

### ProjectServiceImpl Features

1. **Authorization Checks:** All project methods verify user ownership
2. **Soft Delete Pattern:** Delete sets `deletedAt` timestamp instead of hard delete
3. **File Processing:**
   - Validates file size (≤ 50MB)
   - Validates MIME type (application/zip)
   - Validates extension (.zip only)
   - Counts extracted files
   - Detects primary language from file extensions
4. **Pagination:** Uses Spring Data Pageable for cursor-based pagination
5. **Transactional Boundaries:**
   - `@Transactional(readOnly=true)` for queries
   - `@Transactional(readOnly=false)` for mutations
6. **Logging:** Uses SLF4J for audit trails and debugging

---

## File Upload Processing

### ZIP File Processing Pipeline

1. **Validation** (FileParsingServiceImpl.validateFile)
   ```
   Validate File Size (≤ 50MB)
   │
   └─→ Check MIME type (application/zip)
       │
       └─→ Check extension (.zip)
           │
           └─→ File accepted or throw UnsupportedFileTypeException
   ```

2. **Extraction & Analysis** (ZipFileUtil)
   ```
   Extract ZIP
   │
   ├─→ Count files (returns integer count)
   ├─→ Build file tree (creates FileTreeNode hierarchy)
   └─→ Detect primary language (maps extensions to language)
   ```

3. **Language Detection**
   - Java: `.java`, `.class`, `.jar`
   - Python: `.py`, `.pyx`
   - JavaScript: `.js`, `.ts`, `.jsx`, `.tsx`
   - Go: `.go`
   - Rust: `.rs`
   - C++: `.cpp`, `.cc`, `.cxx`, `.h`, `.hpp`
   - C#: `.cs`
   - Ruby: `.rb`
   - PHP: `.php`
   - Swift: `.swift`
   - Kotlin: `.kt`, `.kts`
   - And more...

4. **Project Update**
   ```
   Update project.fileCount = extracted_count
   Update project.primaryLanguage = detected_language
   Update project.lastScannedAt = now()
   Save project
   ```

---

## Unit Testing

### ProjectServiceImplTest
20+ test cases covering:
- **Happy paths:** create, list, find, update, delete, upload, search
- **Authorization:** unauthorized access attempts
- **Validation:** file size, type, extension validation
- **Soft delete:** verifies deletedAt is set
- **Error handling:** not found, file processing errors
- **Language detection:** validates primary language assignment

**Run Tests:**
```bash
mvn test -Dtest=ProjectServiceImplTest
```

### ProjectControllerTest
6+ test cases covering:
- **HTTP Status Codes:** 201, 200, 204, 202, 404, 403, 413, 415
- **Request/Response Binding:** @PathVariable, @RequestBody, @RequestParam
- **Pagination:** Pageable parameter handling
- **File Upload:** MultipartFile parameter binding
- **Error scenarios:** authorization, not found, validation

**Run Tests:**
```bash
mvn test -Dtest=ProjectControllerTest
```

**Run All Tests:**
```bash
mvn test
```

---

## Database Schema

### projects table
```sql
CREATE TABLE projects (
    id BIGSERIAL PRIMARY KEY,
    owner_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    repo_url VARCHAR(500),
    primary_language VARCHAR(50),
    description TEXT,
    file_count INTEGER DEFAULT 0,
    last_scanned_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    deleted_at TIMESTAMP,
    
    CONSTRAINT projects_owner_id_fk FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_projects_owner_deleted (owner_id, deleted_at),
    INDEX idx_projects_updated (updated_at)
);
```

---

## Configuration

### application.yml
```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: validate  # Never use 'create' or 'drop-create' in production
    properties:
      hibernate.jdbc.batch_size: 20
      hibernate.order_inserts: true
      hibernate.order_updates: true
  jackson:
    serialization:
      write-dates-as-timestamps: false
    deserialization:
      fail-on-unknown-properties: false

file:
  upload:
    max-size-bytes: 52428800  # 50MB in bytes
    temp-dir: /tmp/autodoc-uploads
```

### Security (TODO: JWT Integration)
```java
// Current: Hardcoded userId = 1L in controller
// TODO: Extract from SecurityContext
// Long userId = SecurityContextHolder.getContext()
//     .getAuthentication()
//     .getPrincipal().getId();
```

---

## Performance Considerations

1. **Pagination:** Always use paginated endpoints for lists (avoid loading all projects)
2. **Soft Delete:** Queries include `WHERE deletedAt IS NULL` filter; ensure index on (owner_id, deletedAt)
3. **File Processing:** 500MB max extracted size to prevent memory issues
4. **Batch Operations:** Configure Hibernate batch settings for bulk file imports
5. **Caching:** Consider Redis for project metadata caching

---

## Future Enhancements

1. **JWT Authentication:** Extract userId from security context
2. **Async File Processing:** Use Spring @Async or message queues
3. **File Tree API:** `GET /projects/{id}/files` for hierarchical browsing
4. **File Search:** Search within uploaded project files
5. **Version History:** Track file changes over time
6. **Webhooks:** Notify when files are processed
7. **Batch Upload:** Handle multiple ZIP files
8. **Progress Tracking:** WebSocket updates during file processing
9. **AI Analysis:** Detect architecture patterns, dependencies, quality metrics
10. **Export:** Generate reports in PDF/HTML formats

---

## Troubleshooting

### Common Issues

**Issue:** `413 Payload Too Large`
- **Cause:** File exceeds 50MB limit
- **Solution:** Split large projects into multiple ZIPs or increase `file.upload.max-size-bytes`

**Issue:** `415 Unsupported Media Type`
- **Cause:** File is not a ZIP or MIME type mismatch
- **Solution:** Ensure file is a valid .zip archive

**Issue:** `403 Forbidden`
- **Cause:** User doesn't own the project
- **Solution:** Verify project owner_id matches authentication userId

**Issue:** `404 Not Found`
- **Cause:** Project deleted or belongs to different user
- **Solution:** Check if project was soft-deleted; cannot undelete in current version

### Debug Logging
Enable trace-level logging for detailed file processing:
```yaml
logging:
  level:
    com.autodoc.service: DEBUG
    com.autodoc.util: DEBUG
```

---

## Integration Example

```java
// Create project
POST /projects
{
  "name": "MyApp",
  "repoUrl": "https://github.com/user/myapp",
  "primaryLanguage": "Java"
}
// Response: { "id": 1, ... }

// Upload files
POST /projects/1/upload
Content-Type: multipart/form-data
file: myapp-source.zip
// Response: { "projectId": 1, "filesExtracted": 150, "primaryLanguageDetected": "Java" }

// Get project details
GET /projects/1
// Response: { "id": 1, "fileCount": 150, ... }

// Generate README (next phase)
POST /readmes/generate
{
  "projectId": 1,
  "tone": "professional",
  "template": "detailed"
}
```

---

Generated as part of Auto-Doc Phase 3.1: Project Management Module implementation.
