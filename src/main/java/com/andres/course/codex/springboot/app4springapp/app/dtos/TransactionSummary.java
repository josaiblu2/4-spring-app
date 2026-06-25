package com.andres.course.codex.springboot.app4springapp.app.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionSummary(
		BigDecimal income,
		BigDecimal expense,
		BigDecimal balance,
		long transactionCount,
		LocalDate startDate,
		LocalDate endDate) {

	public static TransactionSummary of(BigDecimal income, BigDecimal expense, long transactionCount,
			LocalDate startDate, LocalDate endDate) {
		return new TransactionSummary(income, expense, income.subtract(expense), transactionCount, startDate, endDate);
	}
}
