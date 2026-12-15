package com.revisions.app.presentation;

import com.revisions.app.domain.port.in.EvaluateQuizScoreUseCase;
import com.revisions.app.domain.port.in.ValidateAnswerUseCase;
import com.revisions.app.presentation.dto.AnswerValidationDto;
import com.revisions.app.presentation.dto.ScoreFeedbackDto;
import com.revisions.app.presentation.dto.ValidateAnswerRequest;
import com.revisions.app.presentation.mapper.QuizWebMapper;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class QuizController {

	private final ValidateAnswerUseCase validateAnswerUseCase;
	private final EvaluateQuizScoreUseCase evaluateQuizScoreUseCase;
	private final QuizWebMapper mapper;

	public QuizController(
			ValidateAnswerUseCase validateAnswerUseCase,
			EvaluateQuizScoreUseCase evaluateQuizScoreUseCase,
			QuizWebMapper mapper
	) {
		this.validateAnswerUseCase = validateAnswerUseCase;
		this.evaluateQuizScoreUseCase = evaluateQuizScoreUseCase;
		this.mapper = mapper;
	}

	@PostMapping("/questions/{questionId}/validate")
	public AnswerValidationDto validateAnswer(
			@PathVariable UUID questionId,
			@Valid @RequestBody ValidateAnswerRequest request
	) {
		return mapper.toDto(validateAnswerUseCase.validate(questionId, request.selectedChoiceIds()));
	}

	@GetMapping("/quiz/feedback")
	public ScoreFeedbackDto evaluateScore(
			@RequestParam int score,
			@RequestParam(defaultValue = "20") int total
	) {
		return mapper.toDto(evaluateQuizScoreUseCase.evaluate(score, total));
	}
}
