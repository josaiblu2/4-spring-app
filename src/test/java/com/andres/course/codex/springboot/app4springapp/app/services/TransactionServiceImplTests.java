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

import com.andres.course.codex.springboot.app4springapp.app.models.Transaction;
import com.andres.course.codex.springboot.app4springapp.app.models.TransactionType;
import com.andres.course.codex.springboot.app4springapp.app.repositories.TransactionRepository;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTests {

	@Mock
	private TransactionRepository repository;

	@InjectMocks
	private TransactionServiceImpl service;

	@Test
	void findsAllTransactions() {
		var transactions = List.of(new Transaction(
				"Pago de nomina",
				TransactionType.INCOME,
				new BigDecimal("1500.00"),
				LocalDate.of(2026, 6, 1)));
		when(repository.findAll()).thenReturn(transactions);

		var result = service.findAll();

		assertThat(result).isEqualTo(transactions);
		verify(repository).findAll();
	}
}
