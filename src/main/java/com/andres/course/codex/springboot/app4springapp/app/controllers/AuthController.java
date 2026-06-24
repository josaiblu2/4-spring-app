package com.andres.course.codex.springboot.app4springapp.app.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {

	@GetMapping("/")
	public String home() {
		return "redirect:/transactions";
	}

	@GetMapping("/login")
	public String login() {
		return "auth/login";
	}
}
