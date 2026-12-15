package com.revisions.app.infrastructure.persistence.repository;

import com.revisions.app.infrastructure.persistence.entity.QuestionJpaEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SpringDataQuestionRepository extends JpaRepository<QuestionJpaEntity, UUID> {

	@EntityGraph(attributePaths = {"choices", "section"})
	List<QuestionJpaEntity> findAllBySectionId(UUID sectionId);

	@EntityGraph(attributePaths = {"choices", "section"})
	Optional<QuestionJpaEntity> findWithDetailsById(UUID id);

	@Query("select q.section.id, count(q) from QuestionJpaEntity q group by q.section.id")
	List<Object[]> countGroupedBySection();
}
