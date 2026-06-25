package com.andres.course.codex.springboot.app4springapp.app.mappers;

import org.springframework.stereotype.Component;

import com.andres.course.codex.springboot.app4springapp.app.dtos.UserForm;
import com.andres.course.codex.springboot.app4springapp.app.models.User;

@Component
public class UserMapper {

	public UserForm toForm(User user) {
		return new UserForm(user.getFullname(), user.getEmail(), user.getRole(), "", false);
	}

	public User toEntity(UserForm form, String encodedPassword) {
		return new User(form.fullname(), encodedPassword, form.email(), form.role());
	}

	public void updateEntity(UserForm form, User user) {
		user.setFullname(form.fullname());
		user.setEmail(form.email());
		user.setRole(form.role());
	}
}
