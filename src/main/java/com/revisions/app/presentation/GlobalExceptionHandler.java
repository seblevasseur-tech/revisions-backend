package com.revisions.app.presentation;

import com.revisions.app.domain.exception.InvalidAnswerSelectionException;
import com.revisions.app.domain.exception.QuestionNotFoundException;
import com.revisions.app.domain.exception.SectionNotFoundException;
import com.revisions.app.presentation.dto.ApiErrorDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler({SectionNotFoundException.class, QuestionNotFoundException.class})
	public ResponseEntity<ApiErrorDto> handleNotFound(com.revisions.app.domain.exception.DomainException ex) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body(new ApiErrorDto(ex.getErrorCode(), ex.getMessage()));
	}

	@ExceptionHandler(InvalidAnswerSelectionException.class)
	public ResponseEntity<ApiErrorDto> handleBadRequest(InvalidAnswerSelectionException ex) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
				.body(new ApiErrorDto(ex.getErrorCode(), ex.getMessage()));
	}

	@ExceptionHandler({
			MethodArgumentNotValidException.class,
			MissingServletRequestParameterException.class,
			MethodArgumentTypeMismatchException.class
	})
	public ResponseEntity<ApiErrorDto> handleValidationError(Exception ex) {
		String message = ex instanceof MethodArgumentNotValidException manve
				&& manve.getBindingResult().getFieldError() != null
				? manve.getBindingResult().getFieldError().getDefaultMessage()
				: "Paramètres de requête invalides.";
		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
				.body(new ApiErrorDto("VALIDATION_ERROR", message));
	}
}
