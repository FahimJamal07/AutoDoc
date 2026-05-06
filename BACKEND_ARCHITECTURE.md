# Auto-Doc Backend Architecture (Spring Boot 3, Java 17, PostgreSQL, Maven)

## 1. Architecture Goals

- Clear separation of concerns with layered modules.
- Domain-first design so core entities remain stable as features grow.
- Strong transactional boundaries and predictable error handling.
- API contract isolation through DTOs (never expose entities directly).
- Operational readiness with structured logging and traceable generation jobs.

## 2. Recommended Backend Folder Structure

~~~text
backend/
  pom.xml
  src/
    main/
      java/com/autodoc/
        AutoDocApplication.java
        config/
          JpaConfig.java
          TransactionConfig.java
          WebConfig.java
          JacksonConfig.java
          OpenApiConfig.java
        controller/
          ProjectController.java
          ReadmeController.java
          GenerationController.java
        dto/
          common/
            ApiErrorResponse.java
            PageResponse.java
          project/
            ProjectCreateRequest.java
            ProjectUpdateRequest.java
            ProjectResponse.java
          readme/
            ReadmeGenerateRequest.java
            ReadmeResponse.java
            ReadmeUpdateRequest.java
          generation/
            GenerationHistoryResponse.java
            GenerationStartResponse.java
          user/
            UserResponse.java
        entity/
          BaseEntity.java
          User.java
          Project.java
          ReadmeDocument.java
          GenerationHistory.java
          enums/
            GenerationStatus.java
            ProjectSourceType.java
            UserRole.java
        exception/
          ApiException.java
          ResourceNotFoundException.java
          ValidationException.java
          GenerationFailedException.java
          UnauthorizedProjectAccessException.java
          GlobalExceptionHandler.java
        mapper/
          ProjectMapper.java
          ReadmeMapper.java
          GenerationMapper.java
        repository/
          UserRepository.java
          ProjectRepository.java
          ReadmeRepository.java
          GenerationHistoryRepository.java
        service/
          ProjectService.java
          ReadmeService.java
          GenerationService.java
          FileParsingService.java
          PromptBuilderService.java
          impl/
            ProjectServiceImpl.java
            ReadmeServiceImpl.java
            GenerationServiceImpl.java
        security/
          SecurityConfig.java
          JwtAuthenticationFilter.java
          AuthUserDetailsService.java
        util/
          MarkdownValidator.java
          CorrelationIdUtil.java
      resources/
        application.yml
        application-dev.yml
        application-prod.yml
        logback-spring.xml
    test/
      java/com/autodoc/
        controller/
        service/
        repository/
~~~

Notes:
- Keep controller thin, service rich.
- Put business rules in service/domain-level code, not in controllers or repositories.
- Keep upload parsing and LLM orchestration in dedicated services to avoid fat classes.

## 3. Entity and Model Structure

### 3.1 Core Relationships

- One user has many projects.
- One project has many README documents.
- One README document has many generation history records.
- One generation history record belongs to one user (triggered by) and one README.

### 3.2 Base Auditable Entity

~~~java
package com.autodoc.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "deleted", nullable = false)
    private boolean deleted = false;
}
~~~

### 3.3 User Entity

~~~java
package com.autodoc.entity;

import com.autodoc.entity.enums.UserRole;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "users")
public class User extends BaseEntity {

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "display_name", nullable = false, length = 120)
    private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role = UserRole.USER;

    @OneToMany(mappedBy = "owner")
    private List<Project> projects = new ArrayList<>();
}
~~~

### 3.4 Project Entity

~~~java
package com.autodoc.entity;

import com.autodoc.entity.enums.ProjectSourceType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "projects")
public class Project extends BaseEntity {

    @Column(nullable = false, length = 160)
    private String name;

    @Column(name = "repo_url")
    private String repoUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false, length = 30)
    private ProjectSourceType sourceType;

    @Column(name = "primary_language", length = 40)
    private String primaryLanguage;

    @Column(name = "file_count", nullable = false)
    private Integer fileCount = 0;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @OneToMany(mappedBy = "project")
    private List<ReadmeDocument> readmes = new ArrayList<>();
}
~~~

### 3.5 ReadmeDocument Entity

~~~java
package com.autodoc.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "readme_documents")
public class ReadmeDocument extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(nullable = false, length = 180)
    private String title;

    @Lob
    @Column(name = "markdown_content", nullable = false)
    private String markdownContent;

    @Column(name = "version_number", nullable = false)
    private Integer versionNumber = 1;

    @OneToMany(mappedBy = "readmeDocument")
    private List<GenerationHistory> generationHistory = new ArrayList<>();
}
~~~

### 3.6 GenerationHistory Entity

~~~java
package com.autodoc.entity;

import com.autodoc.entity.enums.GenerationStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "generation_history")
public class GenerationHistory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "readme_id", nullable = false)
    private ReadmeDocument readmeDocument;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "triggered_by_user_id", nullable = false)
    private User triggeredBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private GenerationStatus status;

    @Column(name = "model_name", nullable = false, length = 80)
    private String modelName;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "error_message", length = 1000)
    private String errorMessage;
}
~~~

Recommended indexes:
- users(email unique)
- projects(owner_id, updated_at)
- readme_documents(project_id, version_number)
- generation_history(readme_id, created_at)
- generation_history(triggered_by_user_id, status)

## 4. DTO Classes for API Contracts

### 4.1 Request DTO Examples

~~~java
package com.autodoc.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProjectCreateRequest(
    @NotBlank @Size(max = 160) String name,
    @Size(max = 255) String repoUrl,
    @Size(max = 40) String primaryLanguage
) {}
~~~

~~~java
package com.autodoc.dto.readme;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReadmeGenerateRequest(
    @NotNull Long projectId,
    @NotBlank @Size(max = 80) String template,
    @Size(max = 80) String tone,
    Boolean includeBadges
) {}
~~~

### 4.2 Response DTO Examples

~~~java
package com.autodoc.dto.readme;

import java.time.Instant;

public record ReadmeResponse(
    Long id,
    Long projectId,
    String title,
    String markdownContent,
    Integer versionNumber,
    Instant updatedAt
) {}
~~~

~~~java
package com.autodoc.dto.generation;

import com.autodoc.entity.enums.GenerationStatus;
import java.time.Instant;

public record GenerationHistoryResponse(
    Long id,
    Long readmeId,
    GenerationStatus status,
    String modelName,
    Instant startedAt,
    Instant completedAt,
    String errorMessage
) {}
~~~

### 4.3 Standard Error DTO

~~~java
package com.autodoc.dto.common;

import java.time.Instant;
import java.util.List;

public record ApiErrorResponse(
    Instant timestamp,
    int status,
    String code,
    String message,
    String path,
    String traceId,
    List<String> details
) {}
~~~

## 5. Spring Configuration Setup

### 5.1 application.yml

~~~yaml
spring:
  application:
    name: auto-doc-backend
  datasource:
    url: ${SPRING_DATASOURCE_URL:jdbc:postgresql://localhost:5432/autodoc}
    username: ${SPRING_DATASOURCE_USERNAME:autodoc_user}
    password: ${SPRING_DATASOURCE_PASSWORD:autodoc_pass}
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 20000
  jpa:
    open-in-view: false
    hibernate:
      ddl-auto: validate
    properties:
      hibernate:
        format_sql: false
        jdbc:
          batch_size: 50
        order_inserts: true
        order_updates: true
  jackson:
    default-property-inclusion: non_null

server:
  port: 8080
  servlet:
    context-path: /api

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
~~~

### 5.2 JPA and Auditing Configuration

~~~java
package com.autodoc.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@EnableJpaAuditing
public class JpaConfig {
}
~~~

### 5.3 Transaction Boundaries

~~~java
package com.autodoc.service.impl;

import com.autodoc.dto.readme.ReadmeGenerateRequest;
import com.autodoc.dto.readme.ReadmeResponse;
import com.autodoc.service.GenerationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class GenerationServiceImpl implements GenerationService {

    @Override
    @Transactional
    public ReadmeResponse generate(ReadmeGenerateRequest request, Long userId) {
        // write-heavy orchestration goes here
        // 1) validate ownership
        // 2) create generation_history row with IN_PROGRESS
        // 3) call prompt builder + LLM client
        // 4) persist readme + mark generation SUCCESS/FAILED
        return null;
    }
}
~~~

## 6. Exception Handling Strategy

### 6.1 Custom Exceptions

~~~java
package com.autodoc.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
~~~

~~~java
package com.autodoc.exception;

public class GenerationFailedException extends RuntimeException {
    public GenerationFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
~~~

### 6.2 Global Exception Handler

~~~java
package com.autodoc.exception;

import com.autodoc.dto.common.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        ApiErrorResponse body = new ApiErrorResponse(
            Instant.now(),
            HttpStatus.NOT_FOUND.value(),
            "RESOURCE_NOT_FOUND",
            ex.getMessage(),
            request.getRequestURI(),
            null,
            List.of()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
            .map(err -> err.getField() + ": " + err.getDefaultMessage())
            .toList();

        ApiErrorResponse body = new ApiErrorResponse(
            Instant.now(),
            HttpStatus.BAD_REQUEST.value(),
            "VALIDATION_ERROR",
            "Request validation failed",
            request.getRequestURI(),
            null,
            details
        );
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnknown(Exception ex, HttpServletRequest request) {
        ApiErrorResponse body = new ApiErrorResponse(
            Instant.now(),
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "INTERNAL_ERROR",
            "Unexpected error occurred",
            request.getRequestURI(),
            null,
            List.of()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
~~~

Best practices:
- Include stable error code strings for frontend handling.
- Do not leak stack traces to API clients.
- Log full exception server-side with traceId.

## 7. Logging Configuration

### 7.1 logback-spring.xml Example

~~~xml
<configuration>
    <include resource="org/springframework/boot/logging/logback/defaults.xml" />

    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} %-5level [%thread] [%X{traceId}] %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>

    <logger name="com.autodoc" level="INFO" />
    <logger name="org.springframework.web" level="INFO" />
    <logger name="org.hibernate.SQL" level="WARN" />

    <root level="INFO">
        <appender-ref ref="CONSOLE" />
    </root>
</configuration>
~~~

### 7.2 Correlation ID Filter

~~~java
package com.autodoc.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class CorrelationIdFilter extends OncePerRequestFilter {

    public static final String TRACE_ID = "traceId";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException {

        String traceId = Optional.ofNullable(request.getHeader("X-Trace-Id"))
            .filter(v -> !v.isBlank())
            .orElse(UUID.randomUUID().toString());

        MDC.put(TRACE_ID, traceId);
        response.setHeader("X-Trace-Id", traceId);

        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove(TRACE_ID);
        }
    }
}
~~~

## 8. Scalability and Maintainability Checklist

- Use pagination for list endpoints and avoid unbounded queries.
- Add database indexes based on query patterns, not guesses.
- Keep asynchronous generation pipeline decoupled from synchronous request flow.
- Add optimistic locking with a version column for concurrent README edits.
- Keep read and write service methods explicit with transactional intent.
- Validate all request payloads at API boundary.
- Keep integration clients (LLM APIs, storage) behind interfaces for testability.
- Add unit and integration tests for service logic, repositories, and error contracts.

## 9. Suggested Next Implementation Order

1. Bootstrap backend module and dependencies in Maven.
2. Add entities, repositories, and migration scripts.
3. Implement DTOs and mappers.
4. Implement service layer and transactional generation flow.
5. Add controllers plus global exception handling.
6. Add logging filter and structured logs.
7. Add test suites for service and controller layers.
