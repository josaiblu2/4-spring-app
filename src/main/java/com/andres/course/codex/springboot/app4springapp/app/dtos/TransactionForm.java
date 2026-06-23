package com.andres.course.codex.springboot.app4springapp.app.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import com.andres.course.codex.springboot.app4springapp.app.models.TransactionType;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

public record TransactionForm(
		@NotBlank(message = "La descripcion es obligatoria.")
		@Size(min = 8, max = 140, message = "La descripcion debe tener entre 8 y 140 caracteres.")
		String description,

		@NotNull(message = "Selecciona el tipo de transaccion.")
		TransactionType type,

		@NotNull(message = "El monto es obligatorio.")
		@DecimalMin(value = "0.01", message = "El monto debe ser mayor a 0.")
		@Digits(integer = 12, fraction = 2, message = "El monto permite hasta 12 enteros y 2 decimales.")
		BigDecimal amount,

		@NotNull(message = "La fecha es obligatoria.")
		@PastOrPresent(message = "La fecha no puede ser futura.")
		@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
		LocalDate transactionDate) {

	public static TransactionForm empty() {
		return new TransactionForm("", null, null, LocalDate.now());
	}
}
