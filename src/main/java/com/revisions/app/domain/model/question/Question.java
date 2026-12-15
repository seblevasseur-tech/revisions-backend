package com.revisions.app.domain.model.question;

import com.revisions.app.domain.exception.InvalidAnswerSelectionException;
import com.revisions.app.domain.model.quiz.AnswerValidationResult;
import com.revisions.app.domain.model.quiz.QuizChoiceView;
import com.revisions.app.domain.model.quiz.QuizQuestionView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public record Question(
		UUID id,
		UUID sectionId,
		String code,
		String prompt,
		QuestionType type,
		Difficulty difficulty,
		String subTheme,
		List<AnswerChoice> choices,
		String explanation,
		String trapNote,
		SourceReference sourceReference
) {
	public Question {
		Objects.requireNonNull(id, "question id is required");
		Objects.requireNonNull(sectionId, "sectionId is required");
		if (code == null || code.isBlank()) {
			throw new IllegalArgumentException("question code is required");
		}
		if (prompt == null || prompt.isBlank()) {
			throw new IllegalArgumentException("question prompt is required");
		}
		Objects.requireNonNull(type, "question type is required");
		Objects.requireNonNull(difficulty, "question difficulty is required");
		if (subTheme == null || subTheme.isBlank()) {
			throw new IllegalArgumentException("question subTheme is required");
		}
		Objects.requireNonNull(choices, "question choices are required");
		if (choices.size() < 2) {
			throw new IllegalArgumentException("question " + code + " must have at least 2 choices");
		}
		choices = List.copyOf(choices);
		Set<String> keys = new HashSet<>();
		Set<String> labels = new HashSet<>();
		long correctCount = 0;
		for (AnswerChoice choice : choices) {
			if (!keys.add(choice.choiceKey())) {
				throw new IllegalArgumentException("duplicate choiceKey " + choice.choiceKey() + " in " + code);
			}
			if (!labels.add(choice.label().trim().toLowerCase())) {
				throw new IllegalArgumentException("duplicate choice label in " + code);
			}
			if (choice.correct()) {
				correctCount++;
			}
		}
		if (type == QuestionType.SINGLE_CHOICE && correctCount != 1) {
			throw new IllegalArgumentException(
					"SINGLE_CHOICE question " + code + " must have exactly 1 correct choice, found " + correctCount
			);
		}
		if (type == QuestionType.MULTIPLE_CHOICE && (correctCount < 2 || correctCount >= choices.size())) {
			throw new IllegalArgumentException(
					"MULTIPLE_CHOICE question " + code + " must have between 2 and " + (choices.size() - 1) + " correct choices, found " + correctCount
			);
		}
		if (explanation == null || explanation.isBlank()) {
			throw new IllegalArgumentException("question explanation is required for " + code);
		}
		Objects.requireNonNull(sourceReference, "sourceReference is required for " + code);
	}

	public QuizQuestionView toShuffledView(Random random) {
		List<QuizChoiceView> views = choices.stream()
				.map(c -> new QuizChoiceView(c.id(), c.label()))
				.collect(Collectors.toCollection(ArrayList::new));
		Collections.shuffle(views, random);
		return new QuizQuestionView(id, code, prompt, type, difficulty, subTheme, List.copyOf(views));
	}

	public AnswerValidationResult validateSelection(List<UUID> selectedChoiceIds) {
		if (selectedChoiceIds == null || selectedChoiceIds.isEmpty()) {
			throw new InvalidAnswerSelectionException("Au moins une réponse doit être sélectionnée.");
		}
		Set<UUID> uniqueSelected = new HashSet<>(selectedChoiceIds);
		if (type == QuestionType.SINGLE_CHOICE && uniqueSelected.size() > 1) {
			throw new InvalidAnswerSelectionException("Une seule réponse peut être sélectionnée pour cette question.");
		}
		Set<UUID> validChoiceIds = choices.stream()
				.map(AnswerChoice::id)
				.collect(Collectors.toSet());
		if (!validChoiceIds.containsAll(uniqueSelected)) {
			throw new InvalidAnswerSelectionException("Un ou plusieurs choix sélectionnés n'appartiennent pas à cette question.");
		}
		List<UUID> correctChoiceIds = choices.stream()
				.filter(AnswerChoice::correct)
				.map(AnswerChoice::id)
				.toList();
		boolean isCorrect = uniqueSelected.equals(Set.copyOf(correctChoiceIds));
		return new AnswerValidationResult(
				id,
				isCorrect,
				List.copyOf(uniqueSelected),
				correctChoiceIds,
				explanation,
				trapNote,
				sourceReference
		);
	}
}
