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
import org.springframework.test.context.jdbc.Sql;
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

	@Test
	@Sql(statements = {
			"insert into users (id, fullname, password, email, role, created_at, updated_at) values (90, 'User Menu', '{noop}password', 'user-menu@example.com', 'USER', current_timestamp, current_timestamp)",
			"insert into transactions (id, description, type, amount, transaction_date, user_id, created_at, updated_at) values (90, 'Pago de prueba', 'INCOME', 100.00, '2026-06-01', 90, current_timestamp, current_timestamp)"
	})
	@Sql(statements = {
			"delete from transactions where id = 90",
			"delete from users where id = 90"
	}, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
	void showsUserMenuOnlyForRegularUsers() throws Exception {
		mockMvc.perform(get("/transactions").with(user("user-menu@example.com").roles("USER")))
				.andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Movimientos")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("href=\"/transactions\"")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Inicio de transacciones")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("href=\"/transactions/list\"")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Usuario")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"theme-toggle\"")))
				.andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("href=\"/admin/users\""))));
	}

	@Test
	void showsAdminMenuOnlyForAdmins() throws Exception {
		mockMvc.perform(get("/admin/users").with(user("admin@example.com").roles("ADMIN")))
				.andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Panel Admin")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("href=\"/admin/users\"")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Admin")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"theme-toggle\"")))
				.andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("href=\"/transactions\""))));
	}

	@Test
	void showsLoginWithoutApplicationMenus() throws Exception {
		mockMvc.perform(get("/login"))
				.andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Acceso seguro")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Usuario")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Backoffice de usuarios y accesos")))
				.andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("href=\"/transactions\""))))
				.andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("href=\"/admin/users\""))))
				.andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Salir"))));
	}
}
