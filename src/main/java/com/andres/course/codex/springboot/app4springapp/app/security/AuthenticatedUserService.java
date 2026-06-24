package com.andres.course.codex.springboot.app4springapp.app.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.andres.course.codex.springboot.app4springapp.app.models.User;
import com.andres.course.codex.springboot.app4springapp.app.repositories.UserRepository;

@Service
public class AuthenticatedUserService {

	private final UserRepository userRepository;

	public AuthenticatedUserService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Transactional(readOnly = true)
	public User currentUser() {
		String email = SecurityContextHolder.getContext().getAuthentication().getName();
		return userRepository.findByEmail(email).orElseThrow();
	}
}
