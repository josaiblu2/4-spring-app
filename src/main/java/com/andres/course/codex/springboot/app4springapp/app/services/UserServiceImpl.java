package com.andres.course.codex.springboot.app4springapp.app.services;

import java.util.List;
import java.util.Objects;

import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.andres.course.codex.springboot.app4springapp.app.dtos.UserForm;
import com.andres.course.codex.springboot.app4springapp.app.mappers.UserMapper;
import com.andres.course.codex.springboot.app4springapp.app.models.User;
import com.andres.course.codex.springboot.app4springapp.app.repositories.TransactionRepository;
import com.andres.course.codex.springboot.app4springapp.app.repositories.UserRepository;
import com.andres.course.codex.springboot.app4springapp.app.security.AuthenticatedUserService;

@Service
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;
	private final TransactionRepository transactionRepository;
	private final UserMapper mapper;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticatedUserService authenticatedUserService;

	public UserServiceImpl(UserRepository userRepository, TransactionRepository transactionRepository, UserMapper mapper,
			PasswordEncoder passwordEncoder, AuthenticatedUserService authenticatedUserService) {
		this.userRepository = userRepository;
		this.transactionRepository = transactionRepository;
		this.mapper = mapper;
		this.passwordEncoder = passwordEncoder;
		this.authenticatedUserService = authenticatedUserService;
	}

	@Override
	@Transactional(readOnly = true)
	public List<User> findAll() {
		return userRepository.findAll(Sort.by(Sort.Order.asc("fullname"), Sort.Order.asc("id")));
	}

	@Override
	@Transactional(readOnly = true)
	public UserForm findFormById(Long id) {
		return userRepository.findById(id)
				.map(mapper::toForm)
				.orElseThrow();
	}

	@Override
	@Transactional
	public User save(UserForm form) {
		if (userRepository.existsByEmail(form.email())) {
			throw new IllegalArgumentException("Ya existe un usuario con ese email.");
		}
		return userRepository.save(mapper.toEntity(form, passwordEncoder.encode(form.password())));
	}

	@Override
	@Transactional
	public User update(Long id, UserForm form) {
		if (userRepository.existsByEmailAndIdNot(form.email(), id)) {
			throw new IllegalArgumentException("Ya existe un usuario con ese email.");
		}

		var user = userRepository.findById(id).orElseThrow();
		mapper.updateEntity(form, user);
		if (form.password() != null && !form.password().isBlank()) {
			user.setPassword(passwordEncoder.encode(form.password()));
		}
		return userRepository.save(user);
	}

	@Override
	@Transactional
	public void deleteById(Long id) {
		var user = userRepository.findById(id).orElseThrow();
		if (Objects.equals(authenticatedUserService.currentUser().getId(), id)) {
			throw new IllegalStateException("No puedes eliminar tu propio usuario administrador.");
		}
		if (transactionRepository.countByUserId(id) > 0) {
			throw new IllegalStateException("No puedes eliminar usuarios con transacciones registradas.");
		}
		userRepository.delete(user);
	}
}
