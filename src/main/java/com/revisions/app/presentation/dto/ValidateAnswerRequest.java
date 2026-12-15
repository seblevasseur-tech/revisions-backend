package com.revisions.app.presentation.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import java.util.UUID;

public record ValidateAnswerRequest(
		@NotEmpty(message = "Au moins une réponse doit être sélectionnée.")
		List<UUID> selectedChoiceIds
) {
}
