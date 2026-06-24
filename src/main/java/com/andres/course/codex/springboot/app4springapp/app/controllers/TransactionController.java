package com.andres.course.codex.springboot.app4springapp.app.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.andres.course.codex.springboot.app4springapp.app.dtos.TransactionForm;
import com.andres.course.codex.springboot.app4springapp.app.models.TransactionType;
import com.andres.course.codex.springboot.app4springapp.app.services.TransactionService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/transactions")
public class TransactionController {

	private final TransactionService service;

	public TransactionController(TransactionService service) {
		this.service = service;
	}

	@ModelAttribute("transactionTypes")
	public TransactionType[] transactionTypes() {
		return TransactionType.values();
	}

	@GetMapping
	public String findAll(Model model) {
		model.addAttribute("transactions", service.findAll());
		return "transactions/list";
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
