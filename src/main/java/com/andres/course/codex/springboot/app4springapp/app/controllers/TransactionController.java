package com.andres.course.codex.springboot.app4springapp.app.controllers;

import java.util.List;
import java.util.stream.IntStream;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.andres.course.codex.springboot.app4springapp.app.dtos.TransactionForm;
import com.andres.course.codex.springboot.app4springapp.app.dtos.TransactionSearchCriteria;
import com.andres.course.codex.springboot.app4springapp.app.models.TransactionType;
import com.andres.course.codex.springboot.app4springapp.app.services.TransactionService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/transactions")
public class TransactionController {

	private static final int PAGE_SIZE = 8;
	private static final int PAGE_RANGE_SIZE = 3;

	private final TransactionService service;

	public TransactionController(TransactionService service) {
		this.service = service;
	}

	@ModelAttribute("transactionTypes")
	public TransactionType[] transactionTypes() {
		return TransactionType.values();
	}

	@GetMapping
	public String dashboard(Model model) {
		model.addAttribute("monthlySummary", service.monthlySummary());
		model.addAttribute("overallSummary", service.overallSummary());
		return "transactions/dashboard";
	}

	@GetMapping("/list")
	public String findAll(@ModelAttribute("filters") TransactionSearchCriteria filters,
			@PageableDefault(size = 8)
			@SortDefault.SortDefaults({
					@SortDefault(sort = "transactionDate", direction = Sort.Direction.DESC),
					@SortDefault(sort = "id", direction = Sort.Direction.DESC)
			}) Pageable pageable,
			Model model) {
		var fixedPageable = PageRequest.of(pageable.getPageNumber(), PAGE_SIZE, pageable.getSort());
		var transactionsPage = service.search(filters, fixedPageable);
		model.addAttribute("transactionsPage", transactionsPage);
		model.addAttribute("transactions", transactionsPage.getContent());
		model.addAttribute("pageNumbers", pageNumbers(transactionsPage.getNumber(), transactionsPage.getTotalPages()));
		return "transactions/list";
	}

	private List<Integer> pageNumbers(int currentPage, int totalPages) {
		if (totalPages <= 0) {
			return List.of();
		}

		int firstPage = Math.max(0, currentPage - PAGE_RANGE_SIZE);
		int lastPage = Math.min(totalPages - 1, currentPage + PAGE_RANGE_SIZE);
		return IntStream.rangeClosed(firstPage, lastPage)
				.boxed()
				.toList();
	}

	@GetMapping("/create")
	public String create(Model model) {
		model.addAttribute("transaction", TransactionForm.empty());
		model.addAttribute("formTitle", "Nueva transaccion");
		model.addAttribute("formDescription", "Registra un ingreso o egreso.");
		model.addAttribute("formAction", "/transactions");
		model.addAttribute("submitLabel", "Guardar transaccion");
		return "transactions/form";
	}

	@GetMapping("/{id}/edit")
	public String edit(@PathVariable Long id, Model model) {
		model.addAttribute("transaction", service.findFormById(id));
		model.addAttribute("formTitle", "Editar transaccion");
		model.addAttribute("formDescription", "Actualiza los datos registrados.");
		model.addAttribute("formAction", "/transactions/" + id);
		model.addAttribute("submitLabel", "Implementar cambios");
		return "transactions/form";
	}

	@PostMapping
	public String save(@Valid @ModelAttribute("transaction") TransactionForm form, BindingResult result, Model model) {
		if (result.hasErrors()) {
			return createFormWithDefaults(model, "Nueva transaccion", "Registra un ingreso o egreso.",
					"/transactions", "Guardar transaccion");
		}

		service.save(form);
		return "redirect:/transactions";
	}

	@PostMapping("/{id}")
	public String update(@PathVariable Long id, @Valid @ModelAttribute("transaction") TransactionForm form,
			BindingResult result, Model model) {
		if (result.hasErrors()) {
			return createFormWithDefaults(model, "Editar transaccion", "Actualiza los datos registrados.",
					"/transactions/" + id, "Implementar cambios");
		}

		service.update(id, form);
		return "redirect:/transactions";
	}

	private String createFormWithDefaults(Model model, String title, String description,
			String action, String submitLabel) {
		model.addAttribute("formTitle", title);
		model.addAttribute("formDescription", description);
		model.addAttribute("formAction", action);
		model.addAttribute("submitLabel", submitLabel);
		return "transactions/form";
	}

	@PostMapping("/{id}/delete")
	public String delete(@PathVariable Long id) {
		service.deleteById(id);
		return "redirect:/transactions";
	}
}
