package com.revisions.app.presentation.mapper;

import com.revisions.app.domain.model.question.SourceReference;
import com.revisions.app.domain.model.quiz.AnswerValidationResult;
import com.revisions.app.domain.model.quiz.QuizSession;
import com.revisions.app.domain.model.quiz.ScoreFeedback;
import com.revisions.app.domain.model.section.Section;
import com.revisions.app.domain.model.section.SectionSummary;
import com.revisions.app.presentation.dto.AnswerValidationDto;
import com.revisions.app.presentation.dto.QuizSessionDto;
import com.revisions.app.presentation.dto.ScoreFeedbackDto;
import com.revisions.app.presentation.dto.SectionSummaryDto;
import org.springframework.stereotype.Component;

@Component
public class QuizWebMapper {

	public SectionSummaryDto toDto(SectionSummary summary) {
		Section s = summary.section();
		return new SectionSummaryDto(
				s.id(),
				s.slug(),
				s.title(),
				s.subtitle(),
				s.pdfTitle(),
				s.pageCount(),
				summary.questionCount(),
				s.defaultSessionSize()
		);
	}

	public QuizSessionDto toDto(QuizSession session) {
		Section s = session.section();
		return new QuizSessionDto(
				new QuizSessionDto.SectionRefDto(s.slug(), s.title(), s.pdfTitle(), s.pageCount()),
				session.totalQuestions(),
				session.questions().stream()
						.map(q -> new QuizSessionDto.QuizQuestionDto(
								q.id(),
								q.code(),
								q.prompt(),
								q.type(),
								q.difficulty(),
								q.subTheme(),
								q.choices().stream()
										.map(c -> new QuizSessionDto.QuizChoiceDto(c.id(), c.label()))
										.toList()
						))
						.toList()
		);
	}

	public AnswerValidationDto toDto(AnswerValidationResult result) {
		SourceReference src = result.sourceReference();
		return new AnswerValidationDto(
				result.questionId(),
				result.correct(),
				result.selectedChoiceIds(),
				result.correctChoiceIds(),
				result.explanation(),
				result.trapNote(),
				new AnswerValidationDto.SourceReferenceDto(
						src.pdfTitle(),
						src.pdfPage(),
						src.pdfPageCount(),
						src.originRef(),
						src.excerpt()
				)
		);
	}

	public ScoreFeedbackDto toDto(ScoreFeedback feedback) {
		return new ScoreFeedbackDto(
				feedback.score(),
				feedback.total(),
				feedback.percentage(),
				feedback.tier(),
				feedback.badge(),
				feedback.title(),
				feedback.message()
		);
	}
}
