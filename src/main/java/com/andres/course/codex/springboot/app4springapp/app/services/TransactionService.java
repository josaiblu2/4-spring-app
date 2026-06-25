package com.andres.course.codex.springboot.app4springapp.app.services;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.andres.course.codex.springboot.app4springapp.app.dtos.TransactionForm;
import com.andres.course.codex.springboot.app4springapp.app.dtos.TransactionSearchCriteria;
import com.andres.course.codex.springboot.app4springapp.app.dtos.TransactionSummary;
import com.andres.course.codex.springboot.app4springapp.app.models.Transaction;

public interface TransactionService {

	List<Transaction> findAll();

	Page<Transaction> search(TransactionSearchCriteria criteria, Pageable pageable);

	TransactionSummary monthlySummary();

	TransactionSummary overallSummary();

	TransactionForm findFormById(Long id);

	Transaction save(TransactionForm form);

	Transaction update(Long id, TransactionForm form);

	void deleteById(Long id);
}
