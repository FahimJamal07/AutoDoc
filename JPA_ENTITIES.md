# Auto-Doc JPA Entity Classes

This document summarizes the complete JPA entity model for Auto-Doc, implemented with Spring Boot 3, Hibernate, and PostgreSQL.

## Entity Overview

All entities extend `BaseEntity` which provides:
- `id` (IDENTITY auto-generated)
- `createdAt` (JPA @CreatedDate)
- `updatedAt` (JPA @LastModifiedDate)
- `deletedAt` (soft-delete via Instant, null = active)
- `isDeleted()` helper method

## 1. User Entity

Handles authentication, roles, and provider integration.

**Key Features:**
- Email-based login with bcrypt password hash
- OAuth2 provider support (Google, GitHub, Microsoft, Local)
- Email verification tracking
- Last login timestamp
- One-to-one relationship with UserPreferences (cascade delete)
- One-to-many relationship with Projects

**Validation:**
- `@Email` on email field
- `@NotBlank` on email, passwordHash, displayName
- Size constraints matching schema

**Relationships:**
- `preferences`: OneToOne, cascade all, orphan removal
- `projects`: OneToMany, cascade all, orphan removal

**JSON Serialization:**
- Lombok `@Getter`, `@Setter` auto-generates accessors
- No JSON filters applied (prefer implicit via DTOs)

## 2. UserPreferences Entity

Stores user-specific settings like theme, templates, and editor config.

**Key Features:**
- One-to-one relationship with User
- Theme selection (LIGHT, DARK, SYSTEM)
- Default template and tone for generations
- Auto-save interval (minimum 5 seconds)
- JSONB storage for flexible editor and notification settings
- Uses Hypersistence `@Type(JsonBinaryType.class)` for JSONB support

**Validation:**
- `@Min(5)` on auto_save_interval_seconds
- Size constraints on template and tone

**Relationships:**
- `user`: ManyToOne, fetch LAZY, required

**JSON Serialization:**
- `@JsonIgnore` on user reference to prevent circular serialization
- JSONB columns stored as `Map<String, Object>` with defaults

## 3. Project Entity

Represents a software project / repository to document.

**Key Features:**
- Belongs to a User owner
- Tracks project name, repo URL, language, description
- File count and last scanned timestamp
- Source type (UPLOAD or GIT_REPOSITORY)
- One-to-many relationship with ReadmeDocuments

**Validation:**
- `@NotBlank` on name
- `@Size` constraints on all string fields
- `ProjectSourceType` enum constraint

**Relationships:**
- `owner`: ManyToOne, fetch LAZY, required, refers to User.projects
- `readmes`: OneToMany, cascade all, orphan removal

**JSON Serialization:**
- No circular references; owner user is accessed via ID in DTOs

## 4. ReadmeDocument Entity

Stores generated or edited README content.

**Key Features:**
- Belongs to a Project
- Markdown content stored as TEXT (Lob)
- Rendered HTML cache for quick preview
- Version tracking (incremented on generation)
- Template name and tone metadata
- `is_current` flag to mark active version
- One-to-many relationship with GenerationHistory

**Validation:**
- `@NotBlank` on title and markdownContent
- `@Size` constraints on metadata fields
- Version number > 0

**Relationships:**
- `project`: ManyToOne, fetch LAZY, required
- `generationHistory`: OneToMany, cascade all, orphan removal

**JSON Serialization:**
- Markdown and HTML stored as TEXT; Jackson handles JSON serialization
- Rendered HTML may be null (computed on demand)

## 5. GenerationHistory Entity

Audit log for README generation attempts.

**Key Features:**
- Tracks every generation job
- Status (PENDING, RUNNING, COMPLETED, FAILED, CANCELLED)
- Model name, prompt hash, token counts
- Started and completed timestamps
- Error message for failed generations
- Read-only audit trail (never delete, only soft-delete)

**Validation:**
- `@NotNull` on status, startedAt, modelName
- `@Size` constraints on error messages
- Token counts >= 0 (nullable)

**Relationships:**
- `readmeDocument`: ManyToOne, fetch LAZY, required, CASCADE on delete
- `triggeredBy`: ManyToOne, fetch LAZY, required, RESTRICT on delete (preserve audit)

**JSON Serialization:**
- `@JsonIgnore` on both entity references to prevent expansion in API responses
- StatusDTOs are used for API contracts instead

## Entity Relationship Diagram

~~~text
users (1)
  ├─── (1) user_preferences (1:1, cascade)
  └─── (N) projects (1:N, cascade)

projects (1)
  └─── (N) readme_documents (1:N, cascade)

readme_documents (1)
  └─── (N) generation_history (1:N, cascade)

users (1)
  └─── (N) generation_history (triggered_by) (1:N, restrict on delete)
~~~

## Cascading Delete Strategy

- **User → UserPreferences**: CASCADE + orphan removal (clean up settings)
- **User → Projects**: CASCADE + orphan removal (user data cleanup)
- **Project → ReadmeDocuments**: CASCADE + orphan removal (project-owned data)
- **ReadmeDocument → GenerationHistory**: CASCADE on delete (generation history cleaned with README)
- **User ← GenerationHistory (triggeredBy)**: RESTRICT on delete (preserve who triggered generation)

## Soft Delete Strategy

All entities include `deletedAt` (Instant, nullable):
- Active: `deletedAt IS NULL`
- Soft-deleted: `deletedAt` = timestamp
- Query repositories for active records only via `findBy*AndDeletedAtIsNull()` methods

## Enums Used

- **UserRole**: USER, ADMIN
- **AuthProvider**: LOCAL, GOOGLE, GITHUB, MICROSOFT
- **ProjectSourceType**: UPLOAD, GIT_REPOSITORY
- **GenerationStatus**: PENDING, RUNNING, COMPLETED, FAILED, CANCELLED
- **Theme**: LIGHT, DARK, SYSTEM

## Lombok Annotations Applied

- `@Getter` / `@Setter`: Auto-generate accessors
- `@NoArgsConstructor`: Parameterless constructor (required by JPA)
- `@NoArgsConstructor(access = PROTECTED)` on BaseEntity: Protected constructor (not direct instantiation)

## Validation Annotations

- `@Email`: Email format validation
- `@NotBlank`: Non-empty string
- `@NotNull`: Not null
- `@Size(max = N)`: String length constraint
- `@Min(N)`: Numeric minimum
- `@Column` constraints: NOT NULL, UNIQUE, DEFAULT, CHECK

## Repository Methods

Each repository provides:
- `listByOwnerAndActive()` / listing methods with soft-delete filter
- `findByIdActive()` / finding methods excluding soft-deleted
- Pagination support where applicable
- Custom queries using `@Query` for complex joins

**Example:**
~~~java
List<Project> findByOwner_IdAndDeletedAtIsNull(Long userId);
Page<Project> findByOwner_IdAndDeletedAtIsNullOrderByUpdatedAtDesc(Long userId, Pageable p);
~~~

## Serialization Considerations

- Use **DTOs** for API contracts; never expose entities directly
- Use `@JsonIgnore` on sensitive fields (passwords, deleted markers)
- Use `@JsonIgnore` on circular references (owner → projects → owner)
- JSONB stored as `Map<String, Object>` with Hypersistence support
- Timestamps serialized as ISO-8601 strings (Jackson default)

## Dependencies Added

- `spring-boot-starter-data-jpa`: JPA/Hibernate support
- `spring-boot-starter-validation`: Validation annotations
- `hypersistence-utils-hibernate-63`: JSONB type mapping for PostgreSQL
- `postgresql`: PostgreSQL JDBC driver
- `lombok`: Boilerplate reduction

## Next Steps

1. Add repository tests with `@DataJpaTest`
2. Implement service layer with business logic
3. Create controller layer with request/response DTOs
4. Add Flyway migrations to version the schema
5. Implement soft-delete audit filters (AOP or custom Specification)
