package com.andres.course.codex.springboot.app4springapp.app.controllers;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpServletRequest;

@ControllerAdvice
public class NavigationModelAdvice {

	@ModelAttribute("isAuthenticated")
	public boolean isAuthenticated(HttpServletRequest request) {
		return request.getUserPrincipal() != null;
	}

	@ModelAttribute("isAdmin")
	public boolean isAdmin(HttpServletRequest request) {
		return request.isUserInRole("ADMIN");
	}

	@ModelAttribute("isUser")
	public boolean isUser(HttpServletRequest request) {
		return request.isUserInRole("USER");
	}
}
