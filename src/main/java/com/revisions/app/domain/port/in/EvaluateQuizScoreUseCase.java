package com.revisions.app.domain.port.in;

import com.revisions.app.domain.model.quiz.ScoreFeedback;

public interface EvaluateQuizScoreUseCase {
	ScoreFeedback evaluate(int score, int total);
}
