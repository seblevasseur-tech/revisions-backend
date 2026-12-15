package com.revisions.app.application.service;

import com.revisions.app.domain.exception.InvalidAnswerSelectionException;
import com.revisions.app.domain.exception.QuestionNotFoundException;
import com.revisions.app.domain.exception.SectionNotFoundException;
import com.revisions.app.domain.model.question.Question;
import com.revisions.app.domain.model.quiz.AnswerValidationResult;
import com.revisions.app.domain.model.quiz.QuizQuestionView;
import com.revisions.app.domain.model.quiz.QuizSession;
import com.revisions.app.domain.model.quiz.ScoreFeedback;
import com.revisions.app.domain.model.section.Section;
import com.revisions.app.domain.port.in.DrawQuizSessionUseCase;
import com.revisions.app.domain.port.in.EvaluateQuizScoreUseCase;
import com.revisions.app.domain.port.in.ValidateAnswerUseCase;
import com.revisions.app.domain.port.out.QuestionRepository;
import com.revisions.app.domain.port.out.SectionRepository;
import com.revisions.app.domain.service.ScoreFeedbackEvaluator;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;

public class QuizApplicationService
		implements DrawQuizSessionUseCase, ValidateAnswerUseCase, EvaluateQuizScoreUseCase {

	private static final int MIN_SESSION_SIZE = 1;
	private static final int MAX_SESSION_SIZE = 50;

	private final SectionRepository sectionRepository;
	private final QuestionRepository questionRepository;
	private final ScoreFeedbackEvaluator scoreFeedbackEvaluator;
	private final Random random;

	public QuizApplicationService(
			SectionRepository sectionRepository,
			QuestionRepository questionRepository,
			ScoreFeedbackEvaluator scoreFeedbackEvaluator
	) {
		this(sectionRepository, questionRepository, scoreFeedbackEvaluator, new SecureRandom());
	}

	public QuizApplicationService(
			SectionRepository sectionRepository,
			QuestionRepository questionRepository,
			ScoreFeedbackEvaluator scoreFeedbackEvaluator,
			Random random
	) {
		this.sectionRepository = sectionRepository;
		this.questionRepository = questionRepository;
		this.scoreFeedbackEvaluator = scoreFeedbackEvaluator;
		this.random = random;
	}

	@Override
	@Transactional(readOnly = true)
	public QuizSession draw(String sectionSlug, Integer requestedSize) {
		Section section = sectionRepository.findBySlug(sectionSlug)
				.orElseThrow(() -> new SectionNotFoundException(sectionSlug));

		int targetSize = requestedSize != null ? requestedSize : section.defaultSessionSize();
		if (targetSize < MIN_SESSION_SIZE || targetSize > MAX_SESSION_SIZE) {
			throw new InvalidAnswerSelectionException(
					"La taille de session doit être comprise entre " + MIN_SESSION_SIZE + " et " + MAX_SESSION_SIZE + "."
			);
		}

		List<Question> pool = new ArrayList<>(questionRepository.findAllBySectionId(section.id()));
		Collections.shuffle(pool, random);

		int drawCount = Math.min(targetSize, pool.size());
		List<QuizQuestionView> drawn = pool.subList(0, drawCount).stream()
				.map(q -> q.toShuffledView(random))
				.toList();

		return new QuizSession(section, drawn);
	}

	@Override
	@Transactional(readOnly = true)
	public AnswerValidationResult validate(UUID questionId, List<UUID> selectedChoiceIds) {
		Question question = questionRepository.findById(questionId)
				.orElseThrow(() -> new QuestionNotFoundException(questionId));
		return question.validateSelection(selectedChoiceIds);
	}

	@Override
	public ScoreFeedback evaluate(int score, int total) {
		return scoreFeedbackEvaluator.evaluate(score, total);
	}
}
