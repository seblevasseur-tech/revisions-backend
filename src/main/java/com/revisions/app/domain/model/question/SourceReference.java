package com.revisions.app.domain.model.question;

public record SourceReference(
		String pdfTitle,
		int pdfPage,
		int pdfPageCount,
		String originRef,
		String excerpt
) {
	public SourceReference {
		if (pdfTitle == null || pdfTitle.isBlank()) {
			throw new IllegalArgumentException("source pdfTitle is required");
		}
		if (pdfPageCount <= 0) {
			throw new IllegalArgumentException("source pdfPageCount must be > 0");
		}
		if (pdfPage < 1 || pdfPage > pdfPageCount) {
			throw new IllegalArgumentException(
					"source pdfPage (" + pdfPage + ") must be between 1 and " + pdfPageCount
			);
		}
		if (excerpt == null || excerpt.isBlank()) {
			throw new IllegalArgumentException("source excerpt is required");
		}
	}
}
