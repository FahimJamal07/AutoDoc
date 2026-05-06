package com.autodoc.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.autodoc.entity.ReadmeTemplate;

public interface ReadmeTemplateRepository extends JpaRepository<ReadmeTemplate, Long> {

    @Query("SELECT t FROM ReadmeTemplate t WHERE t.deletedAt IS NULL AND t.active = true AND (t.builtIn = true OR t.owner.id = :userId) ORDER BY t.builtIn DESC, t.updatedAt DESC")
    List<ReadmeTemplate> findVisibleTemplates(Long userId);

    @Query("SELECT t FROM ReadmeTemplate t WHERE t.deletedAt IS NULL AND t.active = true AND t.templateKey = :templateKey ORDER BY t.versionNumber DESC")
    List<ReadmeTemplate> findActiveVersionsByTemplateKey(String templateKey);

    @Query("SELECT t FROM ReadmeTemplate t WHERE t.deletedAt IS NULL AND t.active = true AND t.templateKey = :templateKey ORDER BY t.versionNumber DESC")
    Optional<ReadmeTemplate> findLatestActiveByTemplateKey(String templateKey);

    @Query("SELECT COALESCE(MAX(t.versionNumber), 0) FROM ReadmeTemplate t WHERE t.deletedAt IS NULL AND t.templateKey = :templateKey")
    Integer findMaxVersionByTemplateKey(String templateKey);
}
