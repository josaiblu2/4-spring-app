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
		return "transactions/form";
	}

	@PostMapping
	public String save(@Valid @ModelAttribute("transaction") TransactionForm form, BindingResult result) {
		if (result.hasErrors()) {
			return "transactions/form";
		}

		service.save(form);
		return "redirect:/transactions";
	}

	@PostMapping("/{id}/delete")
	public String delete(@PathVariable Long id) {
		service.deleteById(id);
		return "redirect:/transactions";
	}
}
