package com.andres.course.codex.springboot.app4springapp.app.controllers;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.andres.course.codex.springboot.app4springapp.app.models.Transaction;
import com.andres.course.codex.springboot.app4springapp.app.models.TransactionType;
import com.andres.course.codex.springboot.app4springapp.app.services.TransactionService;

@WebMvcTest(TransactionController.class)
class TransactionControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private TransactionService service;

	@Test
	void listsTransactions() throws Exception {
		var transactions = List.of(new Transaction(
				"Pago de nomina",
				TransactionType.INCOME,
				new BigDecimal("1500.00"),
				LocalDate.of(2026, 6, 1)));
		when(service.findAll()).thenReturn(transactions);

		mockMvc.perform(get("/transactions"))
				.andExpect(status().isOk())
				.andExpect(view().name("transactions/list"))
				.andExpect(model().attribute("transactions", transactions));
	}
}
