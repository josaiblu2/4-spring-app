package com.andres.course.codex.springboot.app4springapp.app.dtos;

import com.andres.course.codex.springboot.app4springapp.app.models.UserRole;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UserForm(
		@NotBlank(message = "El nombre completo es obligatorio.")
		@Size(max = 120, message = "El nombre completo no puede superar 120 caracteres.")
		String fullname,

		@NotBlank(message = "El email es obligatorio.")
		@Email(message = "Ingresa un email valido.")
		@Size(max = 160, message = "El email no puede superar 160 caracteres.")
		String email,

		@NotNull(message = "Selecciona un rol.")
		UserRole role,

		@Size(max = 100, message = "La contrasena no puede superar 100 caracteres.")
		String password,

		boolean passwordRequired) {

	public static UserForm empty() {
		return new UserForm("", "", UserRole.USER, "", true);
	}

	@AssertTrue(message = "La contrasena debe tener al menos 8 caracteres.")
	public boolean isPasswordValid() {
		if (password == null || password.isBlank()) {
			return !passwordRequired;
		}
		return password.length() >= 8;
	}
}
