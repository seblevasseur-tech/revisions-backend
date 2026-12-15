package com.revisions.app.domain.exception;

public class InvalidAnswerSelectionException extends DomainException {

	public InvalidAnswerSelectionException(String message) {
		super("INVALID_ANSWER_SELECTION", message);
	}
}
