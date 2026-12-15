package com.revisions.app.domain.model.quiz;

import com.revisions.app.domain.model.section.Section;
import java.util.List;
import java.util.Objects;

public record QuizSession(
		Section section,
		List<QuizQuestionView> questions
) {
	public QuizSession {
		Objects.requireNonNull(section, "section is required");
		Objects.requireNonNull(questions, "questions are required");
		questions = List.copyOf(questions);
	}

	public int totalQuestions() {
		return questions.size();
	}
}
