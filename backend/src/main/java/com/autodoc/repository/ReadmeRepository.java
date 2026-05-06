package com.autodoc.repository;

import com.autodoc.entity.ReadmeDocument;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ReadmeRepository extends JpaRepository<ReadmeDocument, Long> {
    List<ReadmeDocument> findByProject_IdAndDeletedAtIsNull(Long projectId);

    @Query("SELECT r FROM ReadmeDocument r WHERE r.project.id = :projectId AND r.deletedAt IS NULL AND r.isCurrent = true ORDER BY r.versionNumber DESC")
    Optional<ReadmeDocument> findCurrentReadmeForProject(Long projectId);

    List<ReadmeDocument> findByProject_IdAndDeletedAtIsNullOrderByVersionNumberDesc(Long projectId);

    @Query("SELECT r FROM ReadmeDocument r WHERE r.project.id = :projectId AND r.deletedAt IS NULL AND r.isCurrent = true")
    ReadmeDocument findCurrentByProjectId(Long projectId);

    @Query("SELECT r FROM ReadmeDocument r WHERE r.deletedAt IS NULL AND "
        + "(LOWER(r.title) LIKE LOWER(CONCAT('%', :query, '%')) OR "
        + "LOWER(r.markdownContent) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<ReadmeDocument> search(String query, Pageable pageable);
}
