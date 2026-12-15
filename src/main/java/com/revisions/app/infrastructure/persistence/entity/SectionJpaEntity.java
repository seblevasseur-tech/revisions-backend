package com.revisions.app.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "quiz_sections")
public class SectionJpaEntity {

	@Id
	@Column(name = "id", nullable = false, updatable = false)
	private UUID id;

	@Column(name = "slug", nullable = false, unique = true, length = 120)
	private String slug;

	@Column(name = "title", nullable = false, length = 200)
	private String title;

	@Column(name = "subtitle", length = 400)
	private String subtitle;

	@Column(name = "pdf_title", nullable = false, length = 200)
	private String pdfTitle;

	@Column(name = "page_count", nullable = false)
	private int pageCount;

	@Column(name = "display_order", nullable = false)
	private int displayOrder;

	@Column(name = "default_session_size", nullable = false)
	private int defaultSessionSize;

	public SectionJpaEntity() {
	}

	public UUID getId() {
		return id;
	}

	public void setId(UUID id) {
		this.id = id;
	}

	public String getSlug() {
		return slug;
	}

	public void setSlug(String slug) {
		this.slug = slug;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getSubtitle() {
		return subtitle;
	}

	public void setSubtitle(String subtitle) {
		this.subtitle = subtitle;
	}

	public String getPdfTitle() {
		return pdfTitle;
	}

	public void setPdfTitle(String pdfTitle) {
		this.pdfTitle = pdfTitle;
	}

	public int getPageCount() {
		return pageCount;
	}

	public void setPageCount(int pageCount) {
		this.pageCount = pageCount;
	}

	public int getDisplayOrder() {
		return displayOrder;
	}

	public void setDisplayOrder(int displayOrder) {
		this.displayOrder = displayOrder;
	}

	public int getDefaultSessionSize() {
		return defaultSessionSize;
	}

	public void setDefaultSessionSize(int defaultSessionSize) {
		this.defaultSessionSize = defaultSessionSize;
	}
}
