package com.andres.course.codex.springboot.app4springapp.app.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import com.andres.course.codex.springboot.app4springapp.app.models.TransactionType;

public record TransactionSearchCriteria(
		String query,
		TransactionType type,
		@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
		LocalDate startDate,
		@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
		LocalDate endDate,
		BigDecimal minAmount,
		BigDecimal maxAmount) {

	public TransactionSearchCriteria {
		query = query == null ? null : query.trim();
	}

	public boolean hasFilters() {
		return hasQuery()
				|| type != null
				|| startDate != null
				|| endDate != null
				|| minAmount != null
				|| maxAmount != null;
	}

	public boolean hasQuery() {
		return query != null && !query.isBlank();
	}
}
