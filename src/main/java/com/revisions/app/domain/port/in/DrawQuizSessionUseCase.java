package com.revisions.app.domain.port.in;

import com.revisions.app.domain.model.quiz.QuizSession;

public interface DrawQuizSessionUseCase {
	QuizSession draw(String sectionSlug, Integer requestedSize);
}
