package com.revisions.app.domain.model.question;

import java.util.Objects;
import java.util.UUID;

public record AnswerChoice(
		UUID id,
		String choiceKey,
		String label,
		boolean correct
) {
	public AnswerChoice {
		Objects.requireNonNull(id, "choice id is required");
		if (choiceKey == null || choiceKey.isBlank()) {
			throw new IllegalArgumentException("choiceKey is required");
		}
		if (label == null || label.isBlank()) {
			throw new IllegalArgumentException("choice label is required");
		}
	}
}
