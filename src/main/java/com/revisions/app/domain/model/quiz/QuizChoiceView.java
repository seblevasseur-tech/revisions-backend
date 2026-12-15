package com.revisions.app.domain.model.quiz;

import java.util.UUID;

public record QuizChoiceView(
		UUID id,
		String label
) {
}
