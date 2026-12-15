package com.revisions.app.domain.port.out;

import com.revisions.app.domain.model.section.Section;
import com.revisions.app.domain.model.section.SectionSummary;
import java.util.List;
import java.util.Optional;

public interface SectionRepository {
	List<SectionSummary> findAllSummariesOrdered();

	Optional<Section> findBySlug(String slug);
}
