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
import com.andres.course.codex.springboot.app4springapp.app.models.User;
import com.andres.course.codex.springboot.app4springapp.app.models.UserRole;

@DataJpaTest
class TransactionRepositoryTests {

	@Autowired
	private TransactionRepository repository;

	@Autowired
	private UserRepository userRepository;

	private User user;
	private User otherUser;

	@BeforeEach
	void setUp() {
		user = userRepository.save(new User("Andres Usuario", "encoded-password", "andres@example.com", UserRole.USER));
		otherUser = userRepository.save(new User("Maria Usuario", "encoded-password", "maria@example.com", UserRole.USER));
		repository.save(transaction(
				"Pago de nomina",
				TransactionType.INCOME,
				new BigDecimal("1500.00"),
				LocalDate.of(2026, 6, 1),
				user));
		repository.save(transaction(
				"Compra de despensa",
				TransactionType.EXPENSE,
				new BigDecimal("300.50"),
				LocalDate.of(2026, 6, 3),
				user));
		repository.save(transaction(
				"Venta de producto",
				TransactionType.INCOME,
				new BigDecimal("250.25"),
				LocalDate.of(2026, 6, 10),
				user));
		repository.save(transaction(
				"Ingreso privado",
				TransactionType.INCOME,
				new BigDecimal("999.00"),
				LocalDate.of(2026, 6, 12),
				otherUser));
	}

	private Transaction transaction(String description, TransactionType type, BigDecimal amount,
			LocalDate transactionDate, User user) {
		var transaction = new Transaction(description, type, amount, transactionDate);
		transaction.setUser(user);
		return transaction;
	}

	@Test
	void findsTransactionsByTypeOrderedByTransactionDateDesc() {
		var transactions = repository.findByUserAndTypeOrderByTransactionDateDesc(user, TransactionType.INCOME);

		assertThat(transactions)
				.extracting(Transaction::getDescription)
				.containsExactly("Venta de producto", "Pago de nomina");
	}

	@Test
	void findsTransactionsByTransactionDateRangeOrderedByTransactionDateDesc() {
		var transactions = repository.findByUserAndTransactionDateBetweenOrderByTransactionDateDesc(
				user,
				LocalDate.of(2026, 6, 1),
				LocalDate.of(2026, 6, 5));

		assertThat(transactions)
				.extracting(Transaction::getDescription)
				.containsExactly("Compra de despensa", "Pago de nomina");
	}

	@Test
	void searchesTransactionsByFilters() {
		var transactions = repository.search(
				user,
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
		var totalIncome = repository.sumAmountByUserAndType(user, TransactionType.INCOME);

		assertThat(totalIncome).isEqualByComparingTo("1750.25");
	}

	@Test
	void sumsAmountsByTypeAndTransactionDateRange() {
		var totalIncome = repository.sumAmountByUserAndTypeAndTransactionDateBetween(
				user,
				TransactionType.INCOME,
				LocalDate.of(2026, 6, 1),
				LocalDate.of(2026, 6, 5));

		assertThat(totalIncome).isEqualByComparingTo("1500.00");
	}
}
