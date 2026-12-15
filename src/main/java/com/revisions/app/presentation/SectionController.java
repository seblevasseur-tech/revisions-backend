package com.revisions.app.presentation;

import com.revisions.app.domain.port.in.DrawQuizSessionUseCase;
import com.revisions.app.domain.port.in.ListSectionsUseCase;
import com.revisions.app.presentation.dto.QuizSessionDto;
import com.revisions.app.presentation.dto.SectionSummaryDto;
import com.revisions.app.presentation.mapper.QuizWebMapper;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sections")
public class SectionController {

	private final ListSectionsUseCase listSectionsUseCase;
	private final DrawQuizSessionUseCase drawQuizSessionUseCase;
	private final QuizWebMapper mapper;

	public SectionController(
			ListSectionsUseCase listSectionsUseCase,
			DrawQuizSessionUseCase drawQuizSessionUseCase,
			QuizWebMapper mapper
	) {
		this.listSectionsUseCase = listSectionsUseCase;
		this.drawQuizSessionUseCase = drawQuizSessionUseCase;
		this.mapper = mapper;
	}

	@GetMapping
	public List<SectionSummaryDto> listSections() {
		return listSectionsUseCase.listAll().stream()
				.map(mapper::toDto)
				.toList();
	}

	@GetMapping("/{slug}/session")
	public QuizSessionDto drawSession(
			@PathVariable String slug,
			@RequestParam(name = "size", required = false) Integer size
	) {
		return mapper.toDto(drawQuizSessionUseCase.draw(slug, size));
	}
}
