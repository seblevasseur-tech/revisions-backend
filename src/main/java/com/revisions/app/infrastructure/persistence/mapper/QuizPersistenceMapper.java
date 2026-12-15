package com.revisions.app.infrastructure.persistence.mapper;

import com.revisions.app.domain.model.question.AnswerChoice;
import com.revisions.app.domain.model.question.Question;
import com.revisions.app.domain.model.question.SourceReference;
import com.revisions.app.domain.model.section.Section;
import com.revisions.app.infrastructure.persistence.entity.AnswerChoiceJpaEntity;
import com.revisions.app.infrastructure.persistence.entity.QuestionJpaEntity;
import com.revisions.app.infrastructure.persistence.entity.SectionJpaEntity;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class QuizPersistenceMapper {

	public Section toDomain(SectionJpaEntity entity) {
		return new Section(
				entity.getId(),
				entity.getSlug(),
				entity.getTitle(),
				entity.getSubtitle(),
				entity.getPdfTitle(),
				entity.getPageCount(),
				entity.getDisplayOrder(),
				entity.getDefaultSessionSize()
		);
	}

	public Question toDomain(QuestionJpaEntity entity) {
		SectionJpaEntity section = entity.getSection();
		List<AnswerChoice> choices = entity.getChoices().stream()
				.map(this::toDomain)
				.toList();
		SourceReference sourceReference = new SourceReference(
				section.getPdfTitle(),
				entity.getSourcePdfPage(),
				section.getPageCount(),
				entity.getSourceOriginRef(),
				entity.getSourceExcerpt()
		);
		return new Question(
				entity.getId(),
				section.getId(),
				entity.getCode(),
				entity.getPrompt(),
				entity.getType(),
				entity.getDifficulty(),
				entity.getSubTheme(),
				choices,
				entity.getExplanation(),
				entity.getTrapNote(),
				sourceReference
		);
	}

	private AnswerChoice toDomain(AnswerChoiceJpaEntity entity) {
		return new AnswerChoice(
				entity.getId(),
				entity.getChoiceKey(),
				entity.getLabel(),
				entity.isCorrect()
		);
	}
}
