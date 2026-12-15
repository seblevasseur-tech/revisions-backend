package com.revisions.app.domain.model.quiz;

import com.revisions.app.domain.model.question.SourceReference;
import java.util.List;
import java.util.UUID;

public record AnswerValidationResult(
		UUID questionId,
		boolean correct,
		List<UUID> selectedChoiceIds,
		List<UUID> correctChoiceIds,
		String explanation,
		String trapNote,
		SourceReference sourceReference
) {
}
