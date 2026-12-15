package com.revisions.app.infrastructure.persistence.entity;

import com.revisions.app.domain.model.question.Difficulty;
import com.revisions.app.domain.model.question.QuestionType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "quiz_questions")
public class QuestionJpaEntity {

	@Id
	@Column(name = "id", nullable = false, updatable = false)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "section_id", nullable = false)
	private SectionJpaEntity section;

	@Column(name = "code", nullable = false, unique = true, length = 40)
	private String code;

	@Column(name = "prompt", nullable = false, columnDefinition = "TEXT")
	private String prompt;

	@Enumerated(EnumType.STRING)
	@Column(name = "question_type", nullable = false, length = 30)
	private QuestionType type;

	@Enumerated(EnumType.STRING)
	@Column(name = "difficulty", nullable = false, length = 20)
	private Difficulty difficulty;

	@Column(name = "sub_theme", nullable = false, length = 200)
	private String subTheme;

	@Column(name = "explanation", nullable = false, columnDefinition = "TEXT")
	private String explanation;

	@Column(name = "trap_note", columnDefinition = "TEXT")
	private String trapNote;

	@Column(name = "source_pdf_page", nullable = false)
	private int sourcePdfPage;

	@Column(name = "source_origin_ref", length = 300)
	private String sourceOriginRef;

	@Column(name = "source_excerpt", nullable = false, columnDefinition = "TEXT")
	private String sourceExcerpt;

	@OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@OrderBy("choiceKey ASC")
	private List<AnswerChoiceJpaEntity> choices = new ArrayList<>();

	public QuestionJpaEntity() {
	}

	public UUID getId() {
		return id;
	}

	public void setId(UUID id) {
		this.id = id;
	}

	public SectionJpaEntity getSection() {
		return section;
	}

	public void setSection(SectionJpaEntity section) {
		this.section = section;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getPrompt() {
		return prompt;
	}

	public void setPrompt(String prompt) {
		this.prompt = prompt;
	}

	public QuestionType getType() {
		return type;
	}

	public void setType(QuestionType type) {
		this.type = type;
	}

	public Difficulty getDifficulty() {
		return difficulty;
	}

	public void setDifficulty(Difficulty difficulty) {
		this.difficulty = difficulty;
	}

	public String getSubTheme() {
		return subTheme;
	}

	public void setSubTheme(String subTheme) {
		this.subTheme = subTheme;
	}

	public String getExplanation() {
		return explanation;
	}

	public void setExplanation(String explanation) {
		this.explanation = explanation;
	}

	public String getTrapNote() {
		return trapNote;
	}

	public void setTrapNote(String trapNote) {
		this.trapNote = trapNote;
	}

	public int getSourcePdfPage() {
		return sourcePdfPage;
	}

	public void setSourcePdfPage(int sourcePdfPage) {
		this.sourcePdfPage = sourcePdfPage;
	}

	public String getSourceOriginRef() {
		return sourceOriginRef;
	}

	public void setSourceOriginRef(String sourceOriginRef) {
		this.sourceOriginRef = sourceOriginRef;
	}

	public String getSourceExcerpt() {
		return sourceExcerpt;
	}

	public void setSourceExcerpt(String sourceExcerpt) {
		this.sourceExcerpt = sourceExcerpt;
	}

	public List<AnswerChoiceJpaEntity> getChoices() {
		return choices;
	}

	public void setChoices(List<AnswerChoiceJpaEntity> choices) {
		this.choices = choices;
	}
}
