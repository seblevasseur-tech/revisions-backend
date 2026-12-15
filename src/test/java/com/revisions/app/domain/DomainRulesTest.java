package com.revisions.app.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.revisions.app.domain.exception.InvalidAnswerSelectionException;
import com.revisions.app.domain.model.question.AnswerChoice;
import com.revisions.app.domain.model.question.Difficulty;
import com.revisions.app.domain.model.question.Question;
import com.revisions.app.domain.model.question.QuestionType;
import com.revisions.app.domain.model.question.SourceReference;
import com.revisions.app.domain.model.quiz.AnswerValidationResult;
import com.revisions.app.domain.model.quiz.ScoreFeedback;
import com.revisions.app.domain.model.quiz.ScoreTier;
import com.revisions.app.domain.service.ScoreFeedbackEvaluator;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class DomainRulesTest {

	private Question sampleSingleChoice() {
		UUID qId = UUID.randomUUID();
		UUID sId = UUID.randomUUID();
		return new Question(
				qId,
				sId,
				"TEST-001",
				"Quel est le délai de déclaration d'un vol ?",
				QuestionType.SINGLE_CHOICE,
				Difficulty.TRAP,
				"Sinistre",
				List.of(
						new AnswerChoice(UUID.randomUUID(), "A", "5 jours ouvrés", false),
						new AnswerChoice(UUID.randomUUID(), "B", "2 jours ouvrés", true),
						new AnswerChoice(UUID.randomUUID(), "C", "10 jours calendaires", false),
						new AnswerChoice(UUID.randomUUID(), "D", "30 jours", false)
				),
				"Le vol doit être déclaré sous 2 jours ouvrés.",
				"Ne pas confondre avec le délai général de 5 jours ouvrés.",
				new SourceReference("Macif Habitation", 8, 9, "J1, diapos 96–105", "Délais présentés en J1 : 5 jours ouvrés dans le cas général, 2 jours ouvrés pour le vol.")
		);
	}

	private Question sampleMultipleChoice() {
		UUID qId = UUID.randomUUID();
		UUID sId = UUID.randomUUID();
		return new Question(
				qId,
				sId,
				"TEST-002",
				"Quelles affirmations sont exactes ?",
				QuestionType.MULTIPLE_CHOICE,
				Difficulty.STANDARD,
				"Général",
				List.of(
						new AnswerChoice(UUID.randomUUID(), "A", "Option juste 1", true),
						new AnswerChoice(UUID.randomUUID(), "B", "Option fausse 1", false),
						new AnswerChoice(UUID.randomUUID(), "C", "Option juste 2", true),
						new AnswerChoice(UUID.randomUUID(), "D", "Option fausse 2", false)
				),
				"Les options A et C sont justes.",
				null,
				new SourceReference("Test PDF", 2, 10, "J1", "Extrait justificatif")
		);
	}

	@Test
	void singleChoiceValidationAcceptsExactMatchAndRejectsMultipleSelections() {
		Question q = sampleSingleChoice();
		UUID correctId = q.choices().get(1).id();
		UUID wrongId = q.choices().get(0).id();

		AnswerValidationResult ok = q.validateSelection(List.of(correctId));
		assertThat(ok.correct()).isTrue();
		assertThat(ok.correctChoiceIds()).containsExactly(correctId);
		assertThat(ok.sourceReference().pdfPage()).isEqualTo(8);

		AnswerValidationResult ko = q.validateSelection(List.of(wrongId));
		assertThat(ko.correct()).isFalse();
		assertThat(ko.correctChoiceIds()).containsExactly(correctId);

		assertThatThrownBy(() -> q.validateSelection(List.of(correctId, wrongId)))
				.isInstanceOf(InvalidAnswerSelectionException.class);
		assertThatThrownBy(() -> q.validateSelection(List.of(UUID.randomUUID())))
				.isInstanceOf(InvalidAnswerSelectionException.class);
	}

	@Test
	void multipleChoiceRequiresAllCorrectAnswersAndNoExtra() {
		Question q = sampleMultipleChoice();
		UUID a = q.choices().get(0).id();
		UUID b = q.choices().get(1).id();
		UUID c = q.choices().get(2).id();

		assertThat(q.validateSelection(List.of(a, c)).correct()).isTrue();
		assertThat(q.validateSelection(List.of(a)).correct()).isFalse();
		assertThat(q.validateSelection(List.of(a, b, c)).correct()).isFalse();
	}

	@Test
	void scoreFeedbackEvaluatorMapsAllTiers() {
		ScoreFeedbackEvaluator evaluator = new ScoreFeedbackEvaluator(new Random(42));

		ScoreFeedback low = evaluator.evaluate(3, 20);
		assertThat(low.tier()).isEqualTo(ScoreTier.BCT_ALERT);
		assertThat(low.percentage()).isEqualTo(15);

		assertThat(evaluator.evaluate(6, 20).tier()).isEqualTo(ScoreTier.PROVISOIRE_CONTINGENCE);
		assertThat(evaluator.evaluate(10, 20).tier()).isEqualTo(ScoreTier.REGLE_PROPORTIONNELLE);
		assertThat(evaluator.evaluate(13, 20).tier()).isEqualTo(ScoreTier.FORMULE_ELARGIE);
		assertThat(evaluator.evaluate(16, 20).tier()).isEqualTo(ScoreTier.FORMULE_PROTECTRICE);
		assertThat(evaluator.evaluate(19, 20).tier()).isEqualTo(ScoreTier.EXPERT_ACPR);
		assertThat(evaluator.evaluate(20, 20).tier()).isEqualTo(ScoreTier.SANS_FAUTE_CAPA);

		assertThatThrownBy(() -> evaluator.evaluate(21, 20))
				.isInstanceOf(InvalidAnswerSelectionException.class);
	}
}
