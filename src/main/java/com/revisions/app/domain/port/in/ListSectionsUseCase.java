package com.revisions.app.domain.port.in;

import com.revisions.app.domain.model.section.SectionSummary;
import java.util.List;

public interface ListSectionsUseCase {
	List<SectionSummary> listAll();
}
