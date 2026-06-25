package com.andres.course.codex.springboot.app4springapp.app.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.andres.course.codex.springboot.app4springapp.app.dtos.TransactionForm;
import com.andres.course.codex.springboot.app4springapp.app.dtos.TransactionSearchCriteria;
import com.andres.course.codex.springboot.app4springapp.app.mappers.TransactionMapper;
import com.andres.course.codex.springboot.app4springapp.app.models.Transaction;
import com.andres.course.codex.springboot.app4springapp.app.models.TransactionType;
import com.andres.course.codex.springboot.app4springapp.app.models.User;
import com.andres.course.codex.springboot.app4springapp.app.models.UserRole;
import com.andres.course.codex.springboot.app4springapp.app.repositories.TransactionRepository;
import com.andres.course.codex.springboot.app4springapp.app.security.AuthenticatedUserService;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTests {

	@Mock
	private TransactionRepository repository;

	@Mock
	private TransactionMapper mapper;

	@Mock
	private AuthenticatedUserService authenticatedUserService;

	@InjectMocks
	private TransactionServiceImpl service;

	private final User user = new User("Andres Usuario", "encoded-password", "andres@example.com", UserRole.USER);

	@Test
	void findsAllTransactions() {
		var sort = Sort.by(
				Sort.Order.desc("transactionDate"),
				Sort.Order.desc("id"));
		var transactions = List.of(new Transaction(
				"Pago de nomina",
				TransactionType.INCOME,
				new BigDecimal("1500.00"),
				LocalDate.of(2026, 6, 1)));
		when(authenticatedUserService.currentUser()).thenReturn(user);
		when(repository.findByUser(user, sort)).thenReturn(transactions);

		var result = service.findAll();

		assertThat(result).isEqualTo(transactions);
		verify(repository).findByUser(user, sort);
	}

	@Test
	void searchesTransactionsWithFilters() {
		var criteria = new TransactionSearchCriteria(
				" nomina ",
				TransactionType.INCOME,
				LocalDate.of(2026, 6, 1),
				LocalDate.of(2026, 6, 30),
				new BigDecimal("1000.00"),
				new BigDecimal("2000.00"));
		var transactions = List.of(new Transaction(
				"Pago de nomina",
				TransactionType.INCOME,
				new BigDecimal("1500.00"),
				LocalDate.of(2026, 6, 1)));
		var pageable = PageRequest.of(0, 8, Sort.by(
				Sort.Order.desc("transactionDate"),
				Sort.Order.desc("id")));
		var page = new PageImpl<>(transactions, pageable, transactions.size());
		when(authenticatedUserService.currentUser()).thenReturn(user);
		when(repository.search(
				user,
				"nomina",
				TransactionType.INCOME,
				LocalDate.of(2026, 6, 1),
				LocalDate.of(2026, 6, 30),
				new BigDecimal("1000.00"),
				new BigDecimal("2000.00"),
				pageable)).thenReturn(page);

		var result = service.search(criteria, pageable);

		assertThat(result).isEqualTo(page);
		verify(repository).search(
				user,
				"nomina",
				TransactionType.INCOME,
				LocalDate.of(2026, 6, 1),
				LocalDate.of(2026, 6, 30),
				new BigDecimal("1000.00"),
				new BigDecimal("2000.00"),
				pageable);
	}

	@Test
	void searchesAllTransactionsWhenCriteriaIsEmpty() {
		var pageable = PageRequest.of(0, 8, Sort.by(
				Sort.Order.desc("transactionDate"),
				Sort.Order.desc("id")));
		var transactions = List.of(new Transaction(
				"Pago de nomina",
				TransactionType.INCOME,
				new BigDecimal("1500.00"),
				LocalDate.of(2026, 6, 1)));
		var page = new PageImpl<>(transactions, pageable, transactions.size());
		when(authenticatedUserService.currentUser()).thenReturn(user);
		when(repository.findByUser(user, pageable)).thenReturn(page);

		var result = service.search(new TransactionSearchCriteria(null, null, null, null, null, null), pageable);

		assertThat(result).isEqualTo(page);
		verify(repository).findByUser(user, pageable);
	}

	@Test
	void calculatesMonthlySummary() {
		var currentMonth = java.time.YearMonth.now();
		var startDate = currentMonth.atDay(1);
		var endDate = currentMonth.atEndOfMonth();
		when(authenticatedUserService.currentUser()).thenReturn(user);
		when(repository.sumAmountByUserAndTypeAndTransactionDateBetween(
				user, TransactionType.INCOME, startDate, endDate)).thenReturn(new BigDecimal("2000.00"));
		when(repository.sumAmountByUserAndTypeAndTransactionDateBetween(
				user, TransactionType.EXPENSE, startDate, endDate)).thenReturn(new BigDecimal("750.00"));
		when(repository.countByUserAndTransactionDateBetween(user, startDate, endDate)).thenReturn(3L);

		var result = service.monthlySummary();

		assertThat(result.income()).isEqualByComparingTo("2000.00");
		assertThat(result.expense()).isEqualByComparingTo("750.00");
		assertThat(result.balance()).isEqualByComparingTo("1250.00");
		assertThat(result.transactionCount()).isEqualTo(3L);
		assertThat(result.startDate()).isEqualTo(startDate);
		assertThat(result.endDate()).isEqualTo(endDate);
	}

	@Test
	void calculatesOverallSummary() {
		when(authenticatedUserService.currentUser()).thenReturn(user);
		when(repository.sumAmountByUserAndType(user, TransactionType.INCOME)).thenReturn(new BigDecimal("5000.00"));
		when(repository.sumAmountByUserAndType(user, TransactionType.EXPENSE)).thenReturn(new BigDecimal("1400.00"));
		when(repository.countByUser(user)).thenReturn(8L);

		var result = service.overallSummary();

		assertThat(result.income()).isEqualByComparingTo("5000.00");
		assertThat(result.expense()).isEqualByComparingTo("1400.00");
		assertThat(result.balance()).isEqualByComparingTo("3600.00");
		assertThat(result.transactionCount()).isEqualTo(8L);
		assertThat(result.startDate()).isNull();
		assertThat(result.endDate()).isNull();
	}

	@Test
	void savesTransaction() {
		var form = new TransactionForm(
				"Supermercado",
				TransactionType.EXPENSE,
				new BigDecimal("1640.25"),
				LocalDate.of(2026, 6, 3));
		var transaction = new Transaction(
				"Supermercado",
				TransactionType.EXPENSE,
				new BigDecimal("1640.25"),
				LocalDate.of(2026, 6, 3));
		when(mapper.toEntity(form)).thenReturn(transaction);
		when(authenticatedUserService.currentUser()).thenReturn(user);
		when(repository.save(transaction)).thenReturn(transaction);

		var result = service.save(form);

		assertThat(result).isEqualTo(transaction);
		assertThat(transaction.getUser()).isEqualTo(user);
		verify(mapper).toEntity(form);
		verify(repository).save(transaction);
	}

	@Test
	void findsFormById() {
		var transaction = new Transaction(
				"Pago de nomina",
				TransactionType.INCOME,
				new BigDecimal("1500.00"),
				LocalDate.of(2026, 6, 1));
		var form = new TransactionForm(
				"Pago de nomina",
				TransactionType.INCOME,
				new BigDecimal("1500.00"),
				LocalDate.of(2026, 6, 1));
		when(authenticatedUserService.currentUser()).thenReturn(user);
		when(repository.findByIdAndUser(7L, user)).thenReturn(Optional.of(transaction));
		when(mapper.toForm(transaction)).thenReturn(form);

		var result = service.findFormById(7L);

		assertThat(result).isEqualTo(form);
		verify(repository).findByIdAndUser(7L, user);
		verify(mapper).toForm(transaction);
	}

	@Test
	void updatesTransaction() {
		var form = new TransactionForm(
				"Pago gasolina",
				TransactionType.EXPENSE,
				new BigDecimal("780.50"),
				LocalDate.of(2026, 6, 5));
		var transaction = new Transaction(
				"Pago anterior",
				TransactionType.INCOME,
				new BigDecimal("900.00"),
				LocalDate.of(2026, 6, 1));
		when(authenticatedUserService.currentUser()).thenReturn(user);
		when(repository.findByIdAndUser(7L, user)).thenReturn(Optional.of(transaction));
		when(repository.save(transaction)).thenReturn(transaction);

		var result = service.update(7L, form);

		assertThat(result).isEqualTo(transaction);
		verify(repository).findByIdAndUser(7L, user);
		verify(mapper).updateEntity(form, transaction);
		verify(repository).save(transaction);
	}

	@Test
	void deletesTransactionById() {
		var transaction = new Transaction(
				"Pago gasolina",
				TransactionType.EXPENSE,
				new BigDecimal("780.50"),
				LocalDate.of(2026, 6, 5));
		when(authenticatedUserService.currentUser()).thenReturn(user);
		when(repository.findByIdAndUser(7L, user)).thenReturn(Optional.of(transaction));

		service.deleteById(7L);

		verify(repository).delete(transaction);
	}
}
