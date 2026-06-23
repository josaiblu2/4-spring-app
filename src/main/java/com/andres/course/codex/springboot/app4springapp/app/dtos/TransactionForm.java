package com.andres.course.codex.springboot.app4springapp.app.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import com.andres.course.codex.springboot.app4springapp.app.models.TransactionType;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TransactionForm(
		@NotBlank
		@Size(max = 255)
		String description,

		@NotNull
		TransactionType type,

		@NotNull
		@DecimalMin(value = "0.01")
		BigDecimal amount,

		@NotNull
		@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
		LocalDate transactionDate) {

	public static TransactionForm empty() {
		return new TransactionForm("", TransactionType.EXPENSE, null, LocalDate.now());
	}
}
