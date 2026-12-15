package com.revisions.app.domain.model.quiz;

public record ScoreFeedback(
		int score,
		int total,
		int percentage,
		ScoreTier tier,
		String badge,
		String title,
		String message
) {
}
