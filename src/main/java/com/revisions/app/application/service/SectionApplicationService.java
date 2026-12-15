package com.revisions.app.application.service;

import com.revisions.app.domain.model.section.SectionSummary;
import com.revisions.app.domain.port.in.ListSectionsUseCase;
import com.revisions.app.domain.port.out.SectionRepository;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public class SectionApplicationService implements ListSectionsUseCase {

	private final SectionRepository sectionRepository;

	public SectionApplicationService(SectionRepository sectionRepository) {
		this.sectionRepository = sectionRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public List<SectionSummary> listAll() {
		return sectionRepository.findAllSummariesOrdered();
	}
}
