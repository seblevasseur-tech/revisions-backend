package com.revisions.app.domain.port.out;

import com.revisions.app.domain.model.question.Question;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface QuestionRepository {
	List<Question> findAllBySectionId(UUID sectionId);

	Optional<Question> findById(UUID questionId);
}
