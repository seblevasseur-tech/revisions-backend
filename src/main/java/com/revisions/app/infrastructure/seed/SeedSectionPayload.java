package com.revisions.app.infrastructure.seed;

import com.revisions.app.domain.model.question.Difficulty;
import com.revisions.app.domain.model.question.QuestionType;
import java.util.List;

public record SeedSectionPayload(
		String slug,
		String title,
		String subtitle,
		String pdfTitle,
		int pageCount,
		int displayOrder,
		int defaultSessionSize,
		List<SeedQuestionPayload> questions
) {
	public record SeedQuestionPayload(
			String code,
			String subTheme,
			QuestionType type,
			Difficulty difficulty,
			String prompt,
			List<SeedChoicePayload> choices,
			String explanation,
			String trapNote,
			int sourcePdfPage,
			String sourceOriginRef,
			String sourceExcerpt
	) {
	}

	public record SeedChoicePayload(
			String key,
			String label,
			boolean correct
	) {
	}
}
