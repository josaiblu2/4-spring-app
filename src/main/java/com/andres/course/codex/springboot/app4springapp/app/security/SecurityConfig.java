package com.andres.course.codex.springboot.app4springapp.app.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		return http
				.authorizeHttpRequests(authorize -> authorize
						.requestMatchers("/login", "/css/**", "/js/**", "/images/**", "/webjars/**").permitAll()
						.requestMatchers(PathPatternRequestMatcher.pathPattern("/h2-console/**")).permitAll()
						.requestMatchers("/admin/**").hasRole("ADMIN")
						.requestMatchers("/transactions/**").hasRole("USER")
						.anyRequest().authenticated())
				.formLogin(form -> form
						.loginPage("/login")
						.successHandler((request, response, authentication) -> {
							var isAdmin = authentication.getAuthorities().stream()
									.anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
							response.sendRedirect(isAdmin ? "/admin/users" : "/transactions");
						})
						.permitAll())
				.logout(logout -> logout
						.logoutSuccessUrl("/login?logout")
						.permitAll())
				.csrf(csrf -> csrf
						.ignoringRequestMatchers(PathPatternRequestMatcher.pathPattern("/h2-console/**")))
				.headers(headers -> headers
						.frameOptions(frameOptions -> frameOptions.sameOrigin()))
				.exceptionHandling(exceptionHandling -> exceptionHandling
						.accessDeniedHandler((request, response, accessDeniedException) ->
								response.sendRedirect("/access-denied")))
				.build();
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}
}
