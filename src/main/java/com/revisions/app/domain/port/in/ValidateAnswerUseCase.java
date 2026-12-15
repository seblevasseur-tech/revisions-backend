package com.revisions.app.domain.port.in;

import com.revisions.app.domain.model.quiz.AnswerValidationResult;
import java.util.List;
import java.util.UUID;

public interface ValidateAnswerUseCase {
	AnswerValidationResult validate(UUID questionId, List<UUID> selectedChoiceIds);
}
