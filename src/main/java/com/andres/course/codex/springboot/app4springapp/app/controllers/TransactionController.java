package com.andres.course.codex.springboot.app4springapp.app.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.andres.course.codex.springboot.app4springapp.app.services.TransactionService;

@Controller
@RequestMapping("/transactions")
public class TransactionController {

	private final TransactionService service;

	public TransactionController(TransactionService service) {
		this.service = service;
	}

	@GetMapping
	public String findAll(Model model) {
		model.addAttribute("transactions", service.findAll());
		return "transactions/list";
	}
}
