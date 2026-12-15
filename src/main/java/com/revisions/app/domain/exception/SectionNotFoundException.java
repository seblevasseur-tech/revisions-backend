package com.revisions.app.domain.exception;

public class SectionNotFoundException extends DomainException {

	public SectionNotFoundException(String slug) {
		super("SECTION_NOT_FOUND", "Section introuvable : " + slug);
	}
}
