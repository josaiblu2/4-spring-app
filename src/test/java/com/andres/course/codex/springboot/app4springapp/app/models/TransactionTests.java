package com.andres.course.codex.springboot.app4springapp.app.models;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class TransactionTests {

	@Test
	void initializesAuditFieldsBeforePersisting() {
		Transaction transaction = new Transaction("Pago de nomina", TransactionType.INCOME,
				new BigDecimal("1000.00"), LocalDate.of(2026, 6, 22));

		transaction.prePersist();

		assertThat(transaction.getCreatedAt()).isNotNull();
		assertThat(transaction.getUpdatedAt()).isEqualTo(transaction.getCreatedAt());
	}

	@Test
	void updatesAuditFieldBeforeUpdating() {
		Transaction transaction = new Transaction("Compra de insumos", TransactionType.EXPENSE,
				new BigDecimal("250.50"), LocalDate.of(2026, 6, 22));
		transaction.prePersist();
		LocalDateTime previousUpdatedAt = transaction.getUpdatedAt();

		transaction.preUpdate();

		assertThat(transaction.getUpdatedAt()).isAfterOrEqualTo(previousUpdatedAt);
	}

	@Test
	void exposesTransactionTypeLabels() {
		assertThat(TransactionType.INCOME.getLabel()).isEqualTo("Ingreso");
		assertThat(TransactionType.EXPENSE.getLabel()).isEqualTo("Egreso");
	}
}
