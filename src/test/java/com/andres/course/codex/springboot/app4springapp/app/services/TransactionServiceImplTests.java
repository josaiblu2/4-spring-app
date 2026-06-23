package com.andres.course.codex.springboot.app4springapp.app.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import com.andres.course.codex.springboot.app4springapp.app.dtos.TransactionForm;
import com.andres.course.codex.springboot.app4springapp.app.mappers.TransactionMapper;
import com.andres.course.codex.springboot.app4springapp.app.models.Transaction;
import com.andres.course.codex.springboot.app4springapp.app.models.TransactionType;
import com.andres.course.codex.springboot.app4springapp.app.repositories.TransactionRepository;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTests {

	@Mock
	private TransactionRepository repository;

	@Mock
	private TransactionMapper mapper;

	@InjectMocks
	private TransactionServiceImpl service;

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
		when(repository.findAll(sort)).thenReturn(transactions);

		var result = service.findAll();

		assertThat(result).isEqualTo(transactions);
		verify(repository).findAll(sort);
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
		when(repository.save(transaction)).thenReturn(transaction);

		var result = service.save(form);

		assertThat(result).isEqualTo(transaction);
		verify(mapper).toEntity(form);
		verify(repository).save(transaction);
	}

	@Test
	void deletesTransactionById() {
		service.deleteById(7L);

		verify(repository).deleteById(7L);
	}
}
