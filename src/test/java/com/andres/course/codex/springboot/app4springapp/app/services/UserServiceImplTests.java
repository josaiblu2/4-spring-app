package com.andres.course.codex.springboot.app4springapp.app.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.andres.course.codex.springboot.app4springapp.app.dtos.UserForm;
import com.andres.course.codex.springboot.app4springapp.app.mappers.UserMapper;
import com.andres.course.codex.springboot.app4springapp.app.models.User;
import com.andres.course.codex.springboot.app4springapp.app.models.UserRole;
import com.andres.course.codex.springboot.app4springapp.app.repositories.TransactionRepository;
import com.andres.course.codex.springboot.app4springapp.app.repositories.UserRepository;
import com.andres.course.codex.springboot.app4springapp.app.security.AuthenticatedUserService;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTests {

	@Mock
	private UserRepository userRepository;

	@Mock
	private TransactionRepository transactionRepository;

	@Mock
	private UserMapper mapper;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Mock
	private AuthenticatedUserService authenticatedUserService;

	@InjectMocks
	private UserServiceImpl service;

	@Test
	void savesUserWithEncodedPassword() {
		var form = new UserForm("Nuevo Usuario", "nuevo@example.com", UserRole.USER, "password", true);
		var user = new User("Nuevo Usuario", "encoded-password", "nuevo@example.com", UserRole.USER);
		when(passwordEncoder.encode("password")).thenReturn("encoded-password");
		when(mapper.toEntity(form, "encoded-password")).thenReturn(user);
		when(userRepository.save(user)).thenReturn(user);

		var result = service.save(form);

		assertThat(result).isEqualTo(user);
		verify(userRepository).save(user);
	}

	@Test
	void updatesUserAndKeepsPasswordWhenBlank() {
		var form = new UserForm("Andres Editado", "andres@example.com", UserRole.USER, "", false);
		var user = new User("Andres Usuario", "encoded-password", "andres@example.com", UserRole.USER);
		when(userRepository.findById(2L)).thenReturn(Optional.of(user));
		when(userRepository.save(user)).thenReturn(user);

		var result = service.update(2L, form);

		assertThat(result).isEqualTo(user);
		assertThat(user.getPassword()).isEqualTo("encoded-password");
		verify(mapper).updateEntity(form, user);
	}

	@Test
	void rejectsDeleteWhenUserHasTransactions() {
		var user = new User("Andres Usuario", "encoded-password", "andres@example.com", UserRole.USER);
		var admin = new User("Admin Principal", "encoded-password", "admin@example.com", UserRole.ADMIN);
		when(userRepository.findById(2L)).thenReturn(Optional.of(user));
		when(authenticatedUserService.currentUser()).thenReturn(admin);
		when(transactionRepository.countByUserId(2L)).thenReturn(1L);

		assertThatThrownBy(() -> service.deleteById(2L))
				.isInstanceOf(IllegalStateException.class)
				.hasMessage("No puedes eliminar usuarios con transacciones registradas.");
	}
}
