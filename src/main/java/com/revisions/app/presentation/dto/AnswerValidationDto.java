package com.revisions.app.presentation.dto;

import java.util.List;
import java.util.UUID;

public record AnswerValidationDto(
		UUID questionId,
		boolean correct,
		List<UUID> selectedChoiceIds,
		List<UUID> correctChoiceIds,
		String explanation,
		String trapNote,
		SourceReferenceDto source
) {
	public record SourceReferenceDto(
			String pdfTitle,
			int pdfPage,
			int pdfPageCount,
			String originRef,
			String excerpt
	) {
	}
}
