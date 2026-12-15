package com.revisions.app.domain.model.section;

import java.util.Objects;

public record SectionSummary(
		Section section,
		long questionCount
) {
	public SectionSummary {
		Objects.requireNonNull(section, "section is required");
		if (questionCount < 0) {
			throw new IllegalArgumentException("questionCount must be >= 0");
		}
	}
}
