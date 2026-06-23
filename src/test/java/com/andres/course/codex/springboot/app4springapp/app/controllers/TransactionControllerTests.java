package com.andres.course.codex.springboot.app4springapp.app.controllers;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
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

import com.andres.course.codex.springboot.app4springapp.app.dtos.TransactionForm;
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
				.andExpect(model().attribute("transactions", transactions))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"theme-toggle\"")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("darkMode: 'class'")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("/js/theme.js")));
	}

	@Test
	void showsCreateForm() throws Exception {
		mockMvc.perform(get("/transactions/create"))
				.andExpect(status().isOk())
				.andExpect(view().name("transactions/form"))
				.andExpect(model().attributeExists("transaction"))
				.andExpect(model().attribute("transactionTypes", TransactionType.values()))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Guardar transaccion")));
	}

	@Test
	void savesTransactionAndRedirectsToList() throws Exception {
		var form = new TransactionForm(
				"Supermercado",
				TransactionType.EXPENSE,
				new BigDecimal("1640.25"),
				LocalDate.of(2026, 6, 3));

		mockMvc.perform(post("/transactions")
				.param("description", "Supermercado")
				.param("type", "EXPENSE")
				.param("amount", "1640.25")
				.param("transactionDate", "2026-06-03"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/transactions"));

		verify(service).save(form);
	}

	@Test
	void returnsFormWhenTransactionIsInvalid() throws Exception {
		mockMvc.perform(post("/transactions")
				.param("description", "")
				.param("type", "EXPENSE")
				.param("amount", "0.00")
				.param("transactionDate", "2026-06-03"))
				.andExpect(status().isOk())
				.andExpect(view().name("transactions/form"))
				.andExpect(model().attributeHasFieldErrors("transaction", "description", "amount"));

		verify(service, never()).save(org.mockito.ArgumentMatchers.any(TransactionForm.class));
	}
}
