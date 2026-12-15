package com.revisions.app.presentation.dto;

import java.util.UUID;

public record SectionSummaryDto(
		UUID id,
		String slug,
		String title,
		String subtitle,
		String pdfTitle,
		int pageCount,
		long questionCount,
		int sessionSize
) {
}
