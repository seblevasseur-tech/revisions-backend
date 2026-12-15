package com.revisions.app.presentation.dto;

import com.revisions.app.domain.model.question.Difficulty;
import com.revisions.app.domain.model.question.QuestionType;
import java.util.List;
import java.util.UUID;

public record QuizSessionDto(
		SectionRefDto section,
		int totalQuestions,
		List<QuizQuestionDto> questions
) {
	public record SectionRefDto(
			String slug,
			String title,
			String pdfTitle,
			int pageCount
	) {
	}

	public record QuizQuestionDto(
			UUID id,
			String code,
			String prompt,
			QuestionType type,
			Difficulty difficulty,
			String subTheme,
			List<QuizChoiceDto> choices
	) {
	}

	public record QuizChoiceDto(
			UUID id,
			String label
	) {
	}
}
