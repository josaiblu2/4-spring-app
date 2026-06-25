package com.andres.course.codex.springboot.app4springapp.app.services;

import java.util.List;

import com.andres.course.codex.springboot.app4springapp.app.dtos.UserForm;
import com.andres.course.codex.springboot.app4springapp.app.models.User;

public interface UserService {

	List<User> findAll();

	UserForm findFormById(Long id);

	User save(UserForm form);

	User update(Long id, UserForm form);

	void deleteById(Long id);
}
