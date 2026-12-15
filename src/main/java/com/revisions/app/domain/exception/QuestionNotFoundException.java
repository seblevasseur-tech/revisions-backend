package com.revisions.app.domain.exception;

import java.util.UUID;

public class QuestionNotFoundException extends DomainException {

	public QuestionNotFoundException(UUID questionId) {
		super("QUESTION_NOT_FOUND", "Question introuvable : " + questionId);
	}
}
