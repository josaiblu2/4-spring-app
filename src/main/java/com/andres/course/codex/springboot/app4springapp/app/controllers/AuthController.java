package com.andres.course.codex.springboot.app4springapp.app.controllers;

import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

@Controller
public class AuthController {

	@GetMapping("/")
	public String home(Authentication authentication) {
		if (authentication != null && authentication.getAuthorities().stream()
				.anyMatch(authority -> Objects.equals(authority.getAuthority(), "ROLE_ADMIN"))) {
			return "redirect:/admin/users";
		}
		return "redirect:/transactions";
	}

	@GetMapping("/login")
	public String login() {
		return "auth/login";
	}

	@GetMapping("/access-denied")
	@ResponseStatus(HttpStatus.FORBIDDEN)
	public String accessDenied(Authentication authentication, Model model) {
		if (hasRole(authentication, "ROLE_ADMIN")) {
			model.addAttribute("accessTitle", "Esta zona pertenece al area de usuarios");
			model.addAttribute("accessMessage",
					"Tu sesion administradora esta activa, pero las transacciones pertenecen a cuentas de usuario. Vuelve al backoffice para gestionar usuarios o cierra sesion para entrar con una cuenta operativa.");
			model.addAttribute("primaryActionUrl", "/admin/users");
			model.addAttribute("primaryActionLabel", "Volver al backoffice");
		}
		else {
			model.addAttribute("accessTitle", "Esta zona requiere permisos de administrador");
			model.addAttribute("accessMessage",
					"Tu sesion esta activa, pero tu cuenta no tiene acceso al backoffice. Puedes volver a tus movimientos o cerrar sesion para entrar con una cuenta administradora.");
			model.addAttribute("primaryActionUrl", "/transactions");
			model.addAttribute("primaryActionLabel", "Volver a transacciones");
		}
		return "errors/access-denied";
	}

	private boolean hasRole(Authentication authentication, String role) {
		return authentication != null && authentication.getAuthorities().stream()
				.anyMatch(authority -> Objects.equals(authority.getAuthority(), role));
	}
}
