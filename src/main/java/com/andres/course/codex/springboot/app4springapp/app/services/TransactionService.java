package com.andres.course.codex.springboot.app4springapp.app.services;

import java.util.List;

import com.andres.course.codex.springboot.app4springapp.app.dtos.TransactionForm;
import com.andres.course.codex.springboot.app4springapp.app.models.Transaction;

public interface TransactionService {

	List<Transaction> findAll();

	TransactionForm findFormById(Long id);

	Transaction save(TransactionForm form);

	Transaction update(Long id, TransactionForm form);

	void deleteById(Long id);
}
