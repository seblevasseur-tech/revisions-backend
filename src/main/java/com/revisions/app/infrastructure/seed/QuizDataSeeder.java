package com.revisions.app.infrastructure.seed;

import com.revisions.app.domain.model.question.AnswerChoice;
import com.revisions.app.domain.model.question.Question;
import com.revisions.app.domain.model.question.SourceReference;
import com.revisions.app.domain.model.section.Section;
import com.revisions.app.infrastructure.persistence.entity.AnswerChoiceJpaEntity;
import com.revisions.app.infrastructure.persistence.entity.QuestionJpaEntity;
import com.revisions.app.infrastructure.persistence.entity.SectionJpaEntity;
import com.revisions.app.infrastructure.persistence.repository.SpringDataQuestionRepository;
import com.revisions.app.infrastructure.persistence.repository.SpringDataSectionRepository;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class QuizDataSeeder implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(QuizDataSeeder.class);

	private final ResourcePatternResolver resourceResolver;
	private final ObjectMapper objectMapper;
	private final SpringDataSectionRepository sectionRepository;
	private final SpringDataQuestionRepository questionRepository;

	public QuizDataSeeder(
			ResourcePatternResolver resourceResolver,
			ObjectMapper objectMapper,
			SpringDataSectionRepository sectionRepository,
			SpringDataQuestionRepository questionRepository
	) {
		this.resourceResolver = resourceResolver;
		this.objectMapper = objectMapper;
		this.sectionRepository = sectionRepository;
		this.questionRepository = questionRepository;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) throws IOException {
		seedAll();
	}

	@Transactional
	public int seedAll() throws IOException {
		Resource[] resources = resourceResolver.getResources("classpath*:data/*.json");
		Arrays.sort(resources, Comparator.comparing(r -> r.getFilename() != null ? r.getFilename() : ""));

		int totalSections = 0;
		int totalQuestions = 0;
		Set<String> globalCodes = new HashSet<>();

		for (Resource resource : resources) {
			SeedSectionPayload payload;
			try (InputStream in = resource.getInputStream()) {
				payload = objectMapper.readValue(in, SeedSectionPayload.class);
			}
			int seededInSection = upsertSection(payload, globalCodes);
			totalSections++;
			totalQuestions += seededInSection;
		}

		log.info("QuizDataSeeder completed: {} section(s), {} question(s) synchronized.", totalSections, totalQuestions);
		return totalQuestions;
	}

	private int upsertSection(SeedSectionPayload payload, Set<String> globalCodes) {
		UUID deterministicSectionId = deterministicUuid("section:" + payload.slug());
		SectionJpaEntity sectionEntity = sectionRepository.findBySlug(payload.slug())
				.orElseGet(() -> {
					SectionJpaEntity created = new SectionJpaEntity();
					created.setId(deterministicSectionId);
					return created;
				});

		// Validate domain invariants before persisting
		new Section(
				sectionEntity.getId(),
				payload.slug(),
				payload.title(),
				payload.subtitle(),
				payload.pdfTitle(),
				payload.pageCount(),
				payload.displayOrder(),
				payload.defaultSessionSize()
		);

		sectionEntity.setSlug(payload.slug());
		sectionEntity.setTitle(payload.title());
		sectionEntity.setSubtitle(payload.subtitle());
		sectionEntity.setPdfTitle(payload.pdfTitle());
		sectionEntity.setPageCount(payload.pageCount());
		sectionEntity.setDisplayOrder(payload.displayOrder());
		sectionEntity.setDefaultSessionSize(payload.defaultSessionSize());
		sectionEntity = sectionRepository.save(sectionEntity);

		List<QuestionJpaEntity> existingQuestions = questionRepository.findAllBySectionId(sectionEntity.getId());
		Map<String, QuestionJpaEntity> existingByCode = new HashMap<>();
		for (QuestionJpaEntity existing : existingQuestions) {
			existingByCode.put(existing.getCode(), existing);
		}

		Set<String> incomingCodes = new HashSet<>();
		List<SeedSectionPayload.SeedQuestionPayload> questions = payload.questions() != null ? payload.questions() : List.of();
		for (SeedSectionPayload.SeedQuestionPayload q : questions) {
			if (!globalCodes.add(q.code())) {
				throw new IllegalStateException("Duplicate question code across seed files: " + q.code());
			}
			incomingCodes.add(q.code());

			QuestionJpaEntity qEntity = existingByCode.getOrDefault(q.code(), new QuestionJpaEntity());
			if (qEntity.getId() == null) {
				qEntity.setId(deterministicUuid("question:" + q.code()));
			}
			qEntity.setSection(sectionEntity);
			qEntity.setCode(q.code());
			qEntity.setPrompt(q.prompt());
			qEntity.setType(q.type());
			qEntity.setDifficulty(q.difficulty());
			qEntity.setSubTheme(q.subTheme());
			qEntity.setExplanation(q.explanation());
			qEntity.setTrapNote(q.trapNote());
			qEntity.setSourcePdfPage(q.sourcePdfPage());
			qEntity.setSourceOriginRef(q.sourceOriginRef());
			qEntity.setSourceExcerpt(q.sourceExcerpt());

			Map<String, AnswerChoiceJpaEntity> existingChoicesByKey = new HashMap<>();
			for (AnswerChoiceJpaEntity existingChoice : qEntity.getChoices()) {
				existingChoicesByKey.put(existingChoice.getChoiceKey(), existingChoice);
			}

			Set<String> incomingChoiceKeys = new HashSet<>();
			List<SeedSectionPayload.SeedChoicePayload> choicePayloads = q.choices() != null ? q.choices() : List.of();
			for (SeedSectionPayload.SeedChoicePayload c : choicePayloads) {
				incomingChoiceKeys.add(c.key());
				AnswerChoiceJpaEntity choiceEntity = existingChoicesByKey.get(c.key());
				if (choiceEntity == null) {
					choiceEntity = new AnswerChoiceJpaEntity();
					choiceEntity.setId(deterministicUuid("choice:" + q.code() + ":" + c.key()));
					choiceEntity.setQuestion(qEntity);
					choiceEntity.setChoiceKey(c.key());
					qEntity.getChoices().add(choiceEntity);
				}
				choiceEntity.setLabel(c.label());
				choiceEntity.setCorrect(c.correct());
			}
			qEntity.getChoices().removeIf(c -> !incomingChoiceKeys.contains(c.getChoiceKey()));

			// Enforce all domain invariants strictly on every seeded question
			List<AnswerChoice> domainChoices = qEntity.getChoices().stream()
					.map(c -> new AnswerChoice(c.getId(), c.getChoiceKey(), c.getLabel(), c.isCorrect()))
					.toList();
			new Question(
					qEntity.getId(),
					sectionEntity.getId(),
					qEntity.getCode(),
					qEntity.getPrompt(),
					qEntity.getType(),
					qEntity.getDifficulty(),
					qEntity.getSubTheme(),
					domainChoices,
					qEntity.getExplanation(),
					qEntity.getTrapNote(),
					new SourceReference(
							sectionEntity.getPdfTitle(),
							qEntity.getSourcePdfPage(),
							sectionEntity.getPageCount(),
							qEntity.getSourceOriginRef(),
							qEntity.getSourceExcerpt()
					)
			);

			questionRepository.save(qEntity);
		}

		// Delete stale questions no longer present in JSON
		for (QuestionJpaEntity existing : existingQuestions) {
			if (!incomingCodes.contains(existing.getCode())) {
				questionRepository.delete(existing);
			}
		}

		return questions.size();
	}

	private static UUID deterministicUuid(String key) {
		return UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8));
	}
}
