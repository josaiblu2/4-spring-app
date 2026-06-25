package com.andres.course.codex.springboot.app4springapp.app.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.andres.course.codex.springboot.app4springapp.app.dtos.UserForm;
import com.andres.course.codex.springboot.app4springapp.app.models.UserRole;
import com.andres.course.codex.springboot.app4springapp.app.services.UserService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

	private final UserService userService;

	public AdminUserController(UserService userService) {
		this.userService = userService;
	}

	@ModelAttribute("userRoles")
	public UserRole[] userRoles() {
		return UserRole.values();
	}

	@GetMapping
	public String findAll(Model model) {
		model.addAttribute("users", userService.findAll());
		return "admin/users/list";
	}

	@GetMapping("/create")
	public String create(Model model) {
		model.addAttribute("user", UserForm.empty());
		model.addAttribute("formTitle", "Nuevo usuario");
		model.addAttribute("formDescription", "Crea una cuenta para el acceso a la aplicacion.");
		model.addAttribute("formAction", "/admin/users");
		model.addAttribute("submitLabel", "Guardar usuario");
		return "admin/users/form";
	}

	@GetMapping("/{id}/edit")
	public String edit(@PathVariable Long id, Model model) {
		model.addAttribute("user", userService.findFormById(id));
		model.addAttribute("formTitle", "Editar usuario");
		model.addAttribute("formDescription", "Actualiza los datos de acceso y permisos.");
		model.addAttribute("formAction", "/admin/users/" + id);
		model.addAttribute("submitLabel", "Implementar cambios");
		return "admin/users/form";
	}

	@PostMapping
	public String save(@Valid @ModelAttribute("user") UserForm form, BindingResult result, Model model) {
		if (result.hasErrors()) {
			return createFormWithDefaults(model, "Nuevo usuario", "Crea una cuenta para el acceso a la aplicacion.",
					"/admin/users", "Guardar usuario");
		}

		try {
			userService.save(form);
		}
		catch (IllegalArgumentException ex) {
			result.rejectValue("email", "duplicate", ex.getMessage());
			return createFormWithDefaults(model, "Nuevo usuario", "Crea una cuenta para el acceso a la aplicacion.",
					"/admin/users", "Guardar usuario");
		}
		return "redirect:/admin/users";
	}

	@PostMapping("/{id}")
	public String update(@PathVariable Long id, @Valid @ModelAttribute("user") UserForm form,
			BindingResult result, Model model) {
		if (result.hasErrors()) {
			return createFormWithDefaults(model, "Editar usuario", "Actualiza los datos de acceso y permisos.",
					"/admin/users/" + id, "Implementar cambios");
		}

		try {
			userService.update(id, form);
		}
		catch (IllegalArgumentException ex) {
			result.rejectValue("email", "duplicate", ex.getMessage());
			return createFormWithDefaults(model, "Editar usuario", "Actualiza los datos de acceso y permisos.",
					"/admin/users/" + id, "Implementar cambios");
		}
		return "redirect:/admin/users";
	}

	@PostMapping("/{id}/delete")
	public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		try {
			userService.deleteById(id);
			redirectAttributes.addFlashAttribute("successMessage", "Usuario eliminado.");
		}
		catch (IllegalStateException ex) {
			redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
		}
		return "redirect:/admin/users";
	}

	private String createFormWithDefaults(Model model, String title, String description,
			String action, String submitLabel) {
		model.addAttribute("formTitle", title);
		model.addAttribute("formDescription", description);
		model.addAttribute("formAction", action);
		model.addAttribute("submitLabel", submitLabel);
		return "admin/users/form";
	}
}
