package com.revisions.app.domain.model.quiz;

import com.revisions.app.domain.model.question.Difficulty;
import com.revisions.app.domain.model.question.QuestionType;
import java.util.List;
import java.util.UUID;

public record QuizQuestionView(
		UUID id,
		String code,
		String prompt,
		QuestionType type,
		Difficulty difficulty,
		String subTheme,
		List<QuizChoiceView> choices
) {
}
