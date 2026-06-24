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
						.anyRequest().hasRole("USER"))
				.formLogin(form -> form
						.loginPage("/login")
						.defaultSuccessUrl("/transactions", true)
						.permitAll())
				.logout(logout -> logout
						.logoutSuccessUrl("/login?logout")
						.permitAll())
				.csrf(csrf -> csrf
						.ignoringRequestMatchers(PathPatternRequestMatcher.pathPattern("/h2-console/**")))
				.headers(headers -> headers
						.frameOptions(frameOptions -> frameOptions.sameOrigin()))
				.build();
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}
}
