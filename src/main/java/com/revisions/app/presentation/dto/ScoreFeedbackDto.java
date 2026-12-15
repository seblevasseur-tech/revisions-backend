package com.revisions.app.presentation.dto;

import com.revisions.app.domain.model.quiz.ScoreTier;

public record ScoreFeedbackDto(
		int score,
		int total,
		int percentage,
		ScoreTier tier,
		String badge,
		String title,
		String message
) {
}
