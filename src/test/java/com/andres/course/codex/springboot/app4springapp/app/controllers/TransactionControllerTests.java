package com.andres.course.codex.springboot.app4springapp.app.controllers;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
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
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;

import com.andres.course.codex.springboot.app4springapp.app.dtos.TransactionForm;
import com.andres.course.codex.springboot.app4springapp.app.dtos.TransactionSearchCriteria;
import com.andres.course.codex.springboot.app4springapp.app.dtos.TransactionSummary;
import com.andres.course.codex.springboot.app4springapp.app.models.Transaction;
import com.andres.course.codex.springboot.app4springapp.app.models.TransactionType;
import com.andres.course.codex.springboot.app4springapp.app.services.TransactionService;

@WebMvcTest(TransactionController.class)
@WithMockUser(username = "andres@example.com", roles = "USER")
class TransactionControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private TransactionService service;

	@Test
	void showsDashboard() throws Exception {
		var monthlySummary = TransactionSummary.of(
				new BigDecimal("18500.00"),
				new BigDecimal("8500.00"),
				4,
				LocalDate.of(2026, 6, 1),
				LocalDate.of(2026, 6, 30));
		var overallSummary = TransactionSummary.of(
				new BigDecimal("25000.00"),
				new BigDecimal("12000.00"),
				12,
				null,
				null);
		when(service.monthlySummary()).thenReturn(monthlySummary);
		when(service.overallSummary()).thenReturn(overallSummary);

		mockMvc.perform(get("/transactions"))
				.andExpect(status().isOk())
				.andExpect(view().name("transactions/dashboard"))
				.andExpect(model().attribute("monthlySummary", monthlySummary))
				.andExpect(model().attribute("overallSummary", overallSummary))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Inicio de transacciones")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Mes actual")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Resumen general")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Ver lista completa")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("/transactions/list")));
	}

	@Test
	void listsTransactions() throws Exception {
		var transactions = List.of(new Transaction(
				"Pago de nomina",
				TransactionType.INCOME,
				new BigDecimal("1500.00"),
				LocalDate.of(2026, 6, 1)));
		var transactionsPage = new PageImpl<>(transactions);
		when(service.search(eq(new TransactionSearchCriteria(null, null, null, null, null, null)),
				any(Pageable.class))).thenReturn(transactionsPage);

		mockMvc.perform(get("/transactions/list"))
				.andExpect(status().isOk())
				.andExpect(view().name("transactions/list"))
				.andExpect(model().attribute("transactions", transactions))
				.andExpect(model().attribute("transactionsPage", transactionsPage))
				.andExpect(model().attributeExists("filters"))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Filtros y busqueda")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("darkMode: 'class'")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("/js/theme.js")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("cdn.jsdelivr.net/npm/sweetalert2@11")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("/js/transactions.js")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Editar")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("js-delete-transaction-form")));

		verify(service).search(eq(new TransactionSearchCriteria(null, null, null, null, null, null)),
				org.mockito.ArgumentMatchers.argThat(pageable -> pageable.getPageSize() == 8));
	}

	@Test
	void listsTransactionsWithFilters() throws Exception {
		var transactions = List.of(new Transaction(
				"Pago de nomina",
				TransactionType.INCOME,
				new BigDecimal("1500.00"),
				LocalDate.of(2026, 6, 1)));
		var filters = new TransactionSearchCriteria(
				"nomina",
				TransactionType.INCOME,
				LocalDate.of(2026, 6, 1),
				LocalDate.of(2026, 6, 30),
				new BigDecimal("1000.00"),
				new BigDecimal("2000.00"));
		var transactionsPage = new PageImpl<>(transactions);
		when(service.search(eq(filters), any(Pageable.class))).thenReturn(transactionsPage);

		mockMvc.perform(get("/transactions/list")
				.param("query", "nomina")
				.param("type", "INCOME")
				.param("startDate", "2026-06-01")
				.param("endDate", "2026-06-30")
				.param("minAmount", "1000.00")
				.param("maxAmount", "2000.00"))
				.andExpect(status().isOk())
				.andExpect(view().name("transactions/list"))
				.andExpect(model().attribute("transactions", transactions))
				.andExpect(model().attribute("transactionsPage", transactionsPage))
				.andExpect(model().attribute("filters", filters))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Limpiar filtros")));

		verify(service).search(eq(filters), org.mockito.ArgumentMatchers.argThat(pageable -> pageable.getPageSize() == 8));
	}

	@Test
	void listsTransactionsWithCenteredPageRange() throws Exception {
		var transactions = List.of(new Transaction(
				"Pago de nomina",
				TransactionType.INCOME,
				new BigDecimal("1500.00"),
				LocalDate.of(2026, 6, 1)));
		var pageable = PageRequest.of(6, 8, Sort.by(
				Sort.Order.desc("transactionDate"),
				Sort.Order.desc("id")));
		var transactionsPage = new PageImpl<>(transactions, pageable, 96);
		when(service.search(eq(new TransactionSearchCriteria(null, null, null, null, null, null)),
				any(Pageable.class))).thenReturn(transactionsPage);

		mockMvc.perform(get("/transactions/list").param("page", "6"))
				.andExpect(status().isOk())
				.andExpect(model().attribute("pageNumbers", List.of(3, 4, 5, 6, 7, 8, 9)))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Primera")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Anterior")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Siguiente")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Ultima")));
	}

	@Test
	void showsCreateForm() throws Exception {
		mockMvc.perform(get("/transactions/create"))
				.andExpect(status().isOk())
				.andExpect(view().name("transactions/form"))
				.andExpect(model().attributeExists("transaction"))
				.andExpect(model().attribute("transactionTypes", TransactionType.values()))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Selecciona un tipo")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Guardar transaccion")));
	}

	@Test
	void showsEditForm() throws Exception {
		var form = new TransactionForm(
				"Pago gasolina",
				TransactionType.EXPENSE,
				new BigDecimal("780.50"),
				LocalDate.of(2026, 6, 5));
		when(service.findFormById(7L)).thenReturn(form);

		mockMvc.perform(get("/transactions/7/edit"))
				.andExpect(status().isOk())
				.andExpect(view().name("transactions/form"))
				.andExpect(model().attribute("transaction", form))
				.andExpect(model().attribute("transactionTypes", TransactionType.values()))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Editar transaccion")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Implementar cambios")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("/transactions/7")));
	}

	@Test
	void savesTransactionAndRedirectsToList() throws Exception {
		var form = new TransactionForm(
				"Supermercado",
				TransactionType.EXPENSE,
				new BigDecimal("1640.25"),
				LocalDate.of(2026, 6, 3));

		mockMvc.perform(post("/transactions")
				.with(csrf())
				.param("description", "Supermercado")
				.param("type", "EXPENSE")
				.param("amount", "1640.25")
				.param("transactionDate", "2026-06-03"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/transactions"));

		verify(service).save(form);
	}

	@Test
	void updatesTransactionAndRedirectsToList() throws Exception {
		var form = new TransactionForm(
				"Pago gasolina",
				TransactionType.EXPENSE,
				new BigDecimal("780.50"),
				LocalDate.of(2026, 6, 5));

		mockMvc.perform(post("/transactions/7")
				.with(csrf())
				.param("description", "Pago gasolina")
				.param("type", "EXPENSE")
				.param("amount", "780.50")
				.param("transactionDate", "2026-06-05"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/transactions"));

		verify(service).update(7L, form);
	}

	@Test
	void deletesTransactionAndRedirectsToList() throws Exception {
		mockMvc.perform(post("/transactions/7/delete").with(csrf()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/transactions"));

		verify(service).deleteById(7L);
	}

	@Test
	void returnsFormWhenTransactionIsInvalid() throws Exception {
		mockMvc.perform(post("/transactions")
				.with(csrf())
				.param("description", "")
				.param("type", "")
				.param("amount", "0.00")
				.param("transactionDate", "2026-06-26"))
				.andExpect(status().isOk())
				.andExpect(view().name("transactions/form"))
				.andExpect(model().attributeHasFieldErrors("transaction", "description", "type", "amount", "transactionDate"))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("La descripcion es obligatoria.")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Selecciona el tipo de transaccion.")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("El monto debe ser mayor a 0.")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("La fecha no puede ser futura.")));

		verify(service, never()).save(org.mockito.ArgumentMatchers.any(TransactionForm.class));
	}

	@Test
	void returnsEditFormWhenTransactionUpdateIsInvalid() throws Exception {
		mockMvc.perform(post("/transactions/7")
				.with(csrf())
				.param("description", "")
				.param("type", "")
				.param("amount", "0.00")
				.param("transactionDate", "2026-06-26"))
				.andExpect(status().isOk())
				.andExpect(view().name("transactions/form"))
				.andExpect(model().attributeHasFieldErrors("transaction", "description", "type", "amount", "transactionDate"))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Editar transaccion")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Implementar cambios")));

		verify(service, never()).update(org.mockito.ArgumentMatchers.eq(7L),
				org.mockito.ArgumentMatchers.any(TransactionForm.class));
	}

	@Test
	void returnsFormWhenTransactionHasInvalidFormats() throws Exception {
		mockMvc.perform(post("/transactions")
				.with(csrf())
				.param("description", "Pago gasolina")
				.param("type", "EXPENSE")
				.param("amount", "abc")
				.param("transactionDate", "fecha"))
				.andExpect(status().isOk())
				.andExpect(view().name("transactions/form"))
				.andExpect(model().attributeHasFieldErrors("transaction", "amount", "transactionDate"))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Ingresa un monto valido.")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Ingresa una fecha valida.")));

		verify(service, never()).save(org.mockito.ArgumentMatchers.any(TransactionForm.class));
	}

	@Test
	void returnsFormWhenDescriptionIsTooShort() throws Exception {
		mockMvc.perform(post("/transactions")
				.with(csrf())
				.param("description", "Taxi")
				.param("type", "EXPENSE")
				.param("amount", "120.00")
				.param("transactionDate", "2026-06-03"))
				.andExpect(status().isOk())
				.andExpect(view().name("transactions/form"))
				.andExpect(model().attributeHasFieldErrors("transaction", "description"))
				.andExpect(content().string(org.hamcrest.Matchers.containsString(
						"La descripcion debe tener entre 8 y 140 caracteres.")));

		verify(service, never()).save(org.mockito.ArgumentMatchers.any(TransactionForm.class));
	}
}
