package com.andres.course.codex.springboot.app4springapp.app.security;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void rejectsAdminBackofficeForRegularUsers() throws Exception {
		mockMvc.perform(get("/admin/users").with(user("andres@example.com").roles("USER")))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/access-denied"));
	}

	@Test
	void showsPremiumAccessDeniedPage() throws Exception {
		mockMvc.perform(get("/access-denied").with(user("andres@example.com").roles("USER")))
				.andExpect(status().isForbidden())
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Acceso restringido")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("requiere permisos de administrador")))
				.andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Whitelabel Error Page"))));
	}

	@Test
	void showsAdminSpecificAccessDeniedPage() throws Exception {
		mockMvc.perform(get("/access-denied").with(user("admin@example.com").roles("ADMIN")))
				.andExpect(status().isForbidden())
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Esta zona pertenece al area de usuarios")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Vuelve al backoffice")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Volver al backoffice")))
				.andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("requiere permisos de administrador"))));
	}

	@Test
	void redirectsAdminHomeToBackoffice() throws Exception {
		mockMvc.perform(get("/").with(user("admin@example.com").roles("ADMIN")))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/admin/users"));
	}
}
