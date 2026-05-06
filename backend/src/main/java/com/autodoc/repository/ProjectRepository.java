package com.autodoc.repository;

import com.autodoc.entity.Project;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findByOwner_IdAndDeletedAtIsNull(Long ownerId);

    Page<Project> findByOwner_IdAndDeletedAtIsNullOrderByUpdatedAtDesc(Long ownerId, Pageable pageable);

    @Query("SELECT p FROM Project p WHERE p.id = :id AND p.deletedAt IS NULL")
    Optional<Project> findByIdActive(Long id);
}
