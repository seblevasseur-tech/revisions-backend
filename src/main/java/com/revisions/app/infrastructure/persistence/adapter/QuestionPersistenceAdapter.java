package com.revisions.app.infrastructure.persistence.adapter;

import com.revisions.app.domain.model.question.Question;
import com.revisions.app.domain.port.out.QuestionRepository;
import com.revisions.app.infrastructure.persistence.mapper.QuizPersistenceMapper;
import com.revisions.app.infrastructure.persistence.repository.SpringDataQuestionRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class QuestionPersistenceAdapter implements QuestionRepository {

	private final SpringDataQuestionRepository questionRepository;
	private final QuizPersistenceMapper mapper;

	public QuestionPersistenceAdapter(
			SpringDataQuestionRepository questionRepository,
			QuizPersistenceMapper mapper
	) {
		this.questionRepository = questionRepository;
		this.mapper = mapper;
	}

	@Override
	public List<Question> findAllBySectionId(UUID sectionId) {
		return questionRepository.findAllBySectionId(sectionId).stream()
				.map(mapper::toDomain)
				.toList();
	}

	@Override
	public Optional<Question> findById(UUID questionId) {
		return questionRepository.findWithDetailsById(questionId)
				.map(mapper::toDomain);
	}
}
