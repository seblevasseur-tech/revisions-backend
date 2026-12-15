package com.revisions.app.infrastructure.config;

import com.revisions.app.application.service.QuizApplicationService;
import com.revisions.app.application.service.SectionApplicationService;
import com.revisions.app.domain.port.out.QuestionRepository;
import com.revisions.app.domain.port.out.SectionRepository;
import com.revisions.app.domain.service.ScoreFeedbackEvaluator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

	@Bean
	public ScoreFeedbackEvaluator scoreFeedbackEvaluator() {
		return new ScoreFeedbackEvaluator();
	}

	@Bean
	public SectionApplicationService sectionApplicationService(SectionRepository sectionRepository) {
		return new SectionApplicationService(sectionRepository);
	}

	@Bean
	public QuizApplicationService quizApplicationService(
			SectionRepository sectionRepository,
			QuestionRepository questionRepository,
			ScoreFeedbackEvaluator scoreFeedbackEvaluator
	) {
		return new QuizApplicationService(sectionRepository, questionRepository, scoreFeedbackEvaluator);
	}
}
