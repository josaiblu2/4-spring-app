package com.andres.course.codex.springboot.app4springapp.app.repositories;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import com.andres.course.codex.springboot.app4springapp.app.models.Transaction;
import com.andres.course.codex.springboot.app4springapp.app.models.TransactionType;

@DataJpaTest
class TransactionRepositoryTests {

	@Autowired
	private TransactionRepository repository;

	@BeforeEach
	void setUp() {
		repository.save(new Transaction(
				"Pago de nomina",
				TransactionType.INCOME,
				new BigDecimal("1500.00"),
				LocalDate.of(2026, 6, 1)));
		repository.save(new Transaction(
				"Compra de despensa",
				TransactionType.EXPENSE,
				new BigDecimal("300.50"),
				LocalDate.of(2026, 6, 3)));
		repository.save(new Transaction(
				"Venta de producto",
				TransactionType.INCOME,
				new BigDecimal("250.25"),
				LocalDate.of(2026, 6, 10)));
	}

	@Test
	void findsTransactionsByTypeOrderedByTransactionDateDesc() {
		var transactions = repository.findByTypeOrderByTransactionDateDesc(TransactionType.INCOME);

		assertThat(transactions)
				.extracting(Transaction::getDescription)
				.containsExactly("Venta de producto", "Pago de nomina");
	}

	@Test
	void findsTransactionsByTransactionDateRangeOrderedByTransactionDateDesc() {
		var transactions = repository.findByTransactionDateBetweenOrderByTransactionDateDesc(
				LocalDate.of(2026, 6, 1),
				LocalDate.of(2026, 6, 5));

		assertThat(transactions)
				.extracting(Transaction::getDescription)
				.containsExactly("Compra de despensa", "Pago de nomina");
	}

	@Test
	void searchesTransactionsByFilters() {
		var transactions = repository.search(
				"VENTA",
				TransactionType.INCOME,
				LocalDate.of(2026, 6, 1),
				LocalDate.of(2026, 6, 30),
				new BigDecimal("200.00"),
				new BigDecimal("300.00"),
				PageRequest.of(0, 8, Sort.by(
						Sort.Order.desc("transactionDate"),
						Sort.Order.desc("id"))));

		assertThat(transactions.getContent())
				.singleElement()
				.extracting(Transaction::getDescription)
				.isEqualTo("Venta de producto");
	}

	@Test
	void sumsAmountsByType() {
		var totalIncome = repository.sumAmountByType(TransactionType.INCOME);

		assertThat(totalIncome).isEqualByComparingTo("1750.25");
	}

	@Test
	void sumsAmountsByTypeAndTransactionDateRange() {
		var totalIncome = repository.sumAmountByTypeAndTransactionDateBetween(
				TransactionType.INCOME,
				LocalDate.of(2026, 6, 1),
				LocalDate.of(2026, 6, 5));

		assertThat(totalIncome).isEqualByComparingTo("1500.00");
	}
}
