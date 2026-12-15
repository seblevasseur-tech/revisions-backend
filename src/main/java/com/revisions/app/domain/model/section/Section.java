package com.revisions.app.domain.model.section;

import java.util.Objects;
import java.util.UUID;

public record Section(
		UUID id,
		String slug,
		String title,
		String subtitle,
		String pdfTitle,
		int pageCount,
		int displayOrder,
		int defaultSessionSize
) {
	public Section {
		Objects.requireNonNull(id, "section id is required");
		if (slug == null || slug.isBlank()) {
			throw new IllegalArgumentException("section slug is required");
		}
		if (title == null || title.isBlank()) {
			throw new IllegalArgumentException("section title is required");
		}
		if (pdfTitle == null || pdfTitle.isBlank()) {
			throw new IllegalArgumentException("section pdfTitle is required");
		}
		if (pageCount <= 0) {
			throw new IllegalArgumentException("section pageCount must be > 0");
		}
		if (displayOrder <= 0) {
			throw new IllegalArgumentException("section displayOrder must be > 0");
		}
		if (defaultSessionSize <= 0) {
			throw new IllegalArgumentException("section defaultSessionSize must be > 0");
		}
	}
}
