package com.revisions.app.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "quiz_answer_choices")
public class AnswerChoiceJpaEntity {

	@Id
	@Column(name = "id", nullable = false, updatable = false)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "question_id", nullable = false)
	private QuestionJpaEntity question;

	@Column(name = "choice_key", nullable = false, length = 10)
	private String choiceKey;

	@Column(name = "label", nullable = false, columnDefinition = "TEXT")
	private String label;

	@Column(name = "is_correct", nullable = false)
	private boolean correct;

	public AnswerChoiceJpaEntity() {
	}

	public UUID getId() {
		return id;
	}

	public void setId(UUID id) {
		this.id = id;
	}

	public QuestionJpaEntity getQuestion() {
		return question;
	}

	public void setQuestion(QuestionJpaEntity question) {
		this.question = question;
	}

	public String getChoiceKey() {
		return choiceKey;
	}

	public void setChoiceKey(String choiceKey) {
		this.choiceKey = choiceKey;
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	public boolean isCorrect() {
		return correct;
	}

	public void setCorrect(boolean correct) {
		this.correct = correct;
	}
}
