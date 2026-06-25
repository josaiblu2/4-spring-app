package com.andres.course.codex.springboot.app4springapp.app.controllers;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.andres.course.codex.springboot.app4springapp.app.dtos.UserForm;
import com.andres.course.codex.springboot.app4springapp.app.models.User;
import com.andres.course.codex.springboot.app4springapp.app.models.UserRole;
import com.andres.course.codex.springboot.app4springapp.app.services.UserService;

@WebMvcTest(AdminUserController.class)
@WithMockUser(username = "admin@example.com", roles = "ADMIN")
class AdminUserControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private UserService userService;

	@Test
	void listsUsers() throws Exception {
		var users = List.of(new User("Admin Principal", "encoded-password", "admin@example.com", UserRole.ADMIN));
		when(userService.findAll()).thenReturn(users);

		mockMvc.perform(get("/admin/users"))
				.andExpect(status().isOk())
				.andExpect(view().name("admin/users/list"))
				.andExpect(model().attribute("users", users))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Usuarios")))
				.andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("encoded-password"))));

		verify(userService).findAll();
	}

	@Test
	void showsCreateForm() throws Exception {
		mockMvc.perform(get("/admin/users/create"))
				.andExpect(status().isOk())
				.andExpect(view().name("admin/users/form"))
				.andExpect(model().attributeExists("user"))
				.andExpect(model().attribute("userRoles", UserRole.values()))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Guardar usuario")));
	}

	@Test
	void showsEditFormWithoutPasswordValue() throws Exception {
		var form = new UserForm("Andres Usuario", "andres@example.com", UserRole.USER, "", false);
		when(userService.findFormById(2L)).thenReturn(form);

		mockMvc.perform(get("/admin/users/2/edit"))
				.andExpect(status().isOk())
				.andExpect(view().name("admin/users/form"))
				.andExpect(model().attribute("user", form))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Dejala vacia")))
				.andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("encoded-password"))));
	}

	@Test
	void savesUserAndRedirectsToList() throws Exception {
		var form = new UserForm("Nuevo Usuario", "nuevo@example.com", UserRole.USER, "password", true);

		mockMvc.perform(post("/admin/users")
				.with(csrf())
				.param("fullname", "Nuevo Usuario")
				.param("email", "nuevo@example.com")
				.param("role", "USER")
				.param("password", "password")
				.param("passwordRequired", "true"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/admin/users"));

		verify(userService).save(form);
	}

	@Test
	void returnsFormWhenUserIsInvalid() throws Exception {
		mockMvc.perform(post("/admin/users")
				.with(csrf())
				.param("fullname", "")
				.param("email", "correo")
				.param("role", "")
				.param("password", "short")
				.param("passwordRequired", "true"))
				.andExpect(status().isOk())
				.andExpect(view().name("admin/users/form"))
				.andExpect(model().attributeHasFieldErrors("user", "fullname", "email", "role", "passwordValid"));

		verify(userService, never()).save(org.mockito.ArgumentMatchers.any(UserForm.class));
	}

	@Test
	void deletesUserAndRedirectsToList() throws Exception {
		mockMvc.perform(post("/admin/users/2/delete").with(csrf()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/admin/users"));

		verify(userService).deleteById(2L);
	}
}
