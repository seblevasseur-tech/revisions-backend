package com.revisions.app.infrastructure.persistence.adapter;

import com.revisions.app.domain.model.section.Section;
import com.revisions.app.domain.model.section.SectionSummary;
import com.revisions.app.domain.port.out.SectionRepository;
import com.revisions.app.infrastructure.persistence.mapper.QuizPersistenceMapper;
import com.revisions.app.infrastructure.persistence.repository.SpringDataQuestionRepository;
import com.revisions.app.infrastructure.persistence.repository.SpringDataSectionRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class SectionPersistenceAdapter implements SectionRepository {

	private final SpringDataSectionRepository sectionRepository;
	private final SpringDataQuestionRepository questionRepository;
	private final QuizPersistenceMapper mapper;

	public SectionPersistenceAdapter(
			SpringDataSectionRepository sectionRepository,
			SpringDataQuestionRepository questionRepository,
			QuizPersistenceMapper mapper
	) {
		this.sectionRepository = sectionRepository;
		this.questionRepository = questionRepository;
		this.mapper = mapper;
	}

	@Override
	public List<SectionSummary> findAllSummariesOrdered() {
		Map<UUID, Long> counts = new HashMap<>();
		for (Object[] row : questionRepository.countGroupedBySection()) {
			counts.put((UUID) row[0], (Long) row[1]);
		}
		return sectionRepository.findAllByOrderByDisplayOrderAsc().stream()
				.map(mapper::toDomain)
				.map(section -> new SectionSummary(section, counts.getOrDefault(section.id(), 0L)))
				.toList();
	}

	@Override
	public Optional<Section> findBySlug(String slug) {
		return sectionRepository.findBySlug(slug).map(mapper::toDomain);
	}
}
