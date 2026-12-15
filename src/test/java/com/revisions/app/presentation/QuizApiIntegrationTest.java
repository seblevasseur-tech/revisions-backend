package com.revisions.app.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.revisions.app.infrastructure.seed.QuizDataSeeder;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class QuizApiIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private QuizDataSeeder seeder;

	@Test
	void sectionsAreSeededIdempotentlyAndServeCompleteQuizFlow() throws Exception {
		// Verify idempotency: re-running seedAll keeps exact same counts
		int firstCount = seeder.seedAll();
		int secondCount = seeder.seedAll();
		assertThat(secondCount).isEqualTo(firstCount);
		assertThat(firstCount).isGreaterThanOrEqualTo(450);

		// 1. GET /api/sections
		MvcResult sectionsResult = mockMvc.perform(get("/api/sections"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(6))
				.andReturn();

		JsonNode sections = objectMapper.readTree(sectionsResult.getResponse().getContentAsString());
		for (JsonNode section : sections) {
			assertThat(section.get("questionCount").asLong()).isGreaterThanOrEqualTo(50);
			assertThat(section.get("sessionSize").asInt()).isEqualTo(20);
		}

		// 2. GET /api/sections/macif-habitation/session -> 20 distinct questions without answers leaked
		MvcResult sessionResult = mockMvc.perform(get("/api/sections/macif-habitation/session"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalQuestions").value(20))
				.andExpect(jsonPath("$.questions.length()").value(20))
				.andReturn();

		JsonNode sessionJson = objectMapper.readTree(sessionResult.getResponse().getContentAsString());
		JsonNode firstQuestion = sessionJson.get("questions").get(0);
		assertThat(firstQuestion.has("explanation")).isFalse();
		assertThat(firstQuestion.has("sourceExcerpt")).isFalse();
		assertThat(firstQuestion.get("choices").size()).isEqualTo(4);
		assertThat(firstQuestion.get("choices").get(0).has("correct")).isFalse();

		UUID questionId = UUID.fromString(firstQuestion.get("id").asText());
		UUID selectedChoiceId = UUID.fromString(firstQuestion.get("choices").get(0).get("id").asText());

		// 3. POST /api/questions/{id}/validate -> returns correction + source excerpt + PDF page
		String body = objectMapper.writeValueAsString(
				new com.revisions.app.presentation.dto.ValidateAnswerRequest(List.of(selectedChoiceId))
		);
		mockMvc.perform(post("/api/questions/" + questionId + "/validate")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.questionId").value(questionId.toString()))
				.andExpect(jsonPath("$.correctChoiceIds").isNotEmpty())
				.andExpect(jsonPath("$.explanation").isNotEmpty())
				.andExpect(jsonPath("$.source.pdfTitle").value("Macif Habitation"))
				.andExpect(jsonPath("$.source.pdfPage").isNumber())
				.andExpect(jsonPath("$.source.excerpt").isNotEmpty());

		// 4. GET /api/quiz/feedback?score=17&total=20
		mockMvc.perform(get("/api/quiz/feedback").param("score", "17").param("total", "20"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.score").value(17))
				.andExpect(jsonPath("$.total").value(20))
				.andExpect(jsonPath("$.tier").value("FORMULE_PROTECTRICE"))
				.andExpect(jsonPath("$.title").isNotEmpty())
				.andExpect(jsonPath("$.message").isNotEmpty());

		// 5. Unknown section -> 404
		mockMvc.perform(get("/api/sections/inexistante/session"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("SECTION_NOT_FOUND"));
	}
}
