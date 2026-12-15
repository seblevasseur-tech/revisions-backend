package com.revisions.app.infrastructure.persistence.repository;

import com.revisions.app.infrastructure.persistence.entity.SectionJpaEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataSectionRepository extends JpaRepository<SectionJpaEntity, UUID> {

	Optional<SectionJpaEntity> findBySlug(String slug);

	List<SectionJpaEntity> findAllByOrderByDisplayOrderAsc();
}
