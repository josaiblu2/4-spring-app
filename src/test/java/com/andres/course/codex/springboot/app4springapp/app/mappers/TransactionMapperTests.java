package com.andres.course.codex.springboot.app4springapp.app.mappers;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.andres.course.codex.springboot.app4springapp.app.dtos.TransactionForm;
import com.andres.course.codex.springboot.app4springapp.app.models.Transaction;
import com.andres.course.codex.springboot.app4springapp.app.models.TransactionType;

class TransactionMapperTests {

	private final TransactionMapper mapper = new TransactionMapper();

	@Test
	void mapsTransactionToForm() {
		var transaction = new Transaction(
				"Pago gasolina",
				TransactionType.EXPENSE,
				new BigDecimal("780.50"),
				LocalDate.of(2026, 6, 5));

		var form = mapper.toForm(transaction);

		assertThat(form.description()).isEqualTo("Pago gasolina");
		assertThat(form.type()).isEqualTo(TransactionType.EXPENSE);
		assertThat(form.amount()).isEqualByComparingTo("780.50");
		assertThat(form.transactionDate()).isEqualTo(LocalDate.of(2026, 6, 5));
	}

	@Test
	void updatesExistingTransactionFromForm() {
		var transaction = new Transaction(
				"Pago anterior",
				TransactionType.INCOME,
				new BigDecimal("900.00"),
				LocalDate.of(2026, 6, 1));
		var form = new TransactionForm(
				"Pago gasolina",
				TransactionType.EXPENSE,
				new BigDecimal("780.50"),
				LocalDate.of(2026, 6, 5));

		mapper.updateEntity(form, transaction);

		assertThat(transaction.getDescription()).isEqualTo("Pago gasolina");
		assertThat(transaction.getType()).isEqualTo(TransactionType.EXPENSE);
		assertThat(transaction.getAmount()).isEqualByComparingTo("780.50");
		assertThat(transaction.getTransactionDate()).isEqualTo(LocalDate.of(2026, 6, 5));
	}
}
