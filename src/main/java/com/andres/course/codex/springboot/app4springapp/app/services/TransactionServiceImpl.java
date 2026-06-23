package com.andres.course.codex.springboot.app4springapp.app.services;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.andres.course.codex.springboot.app4springapp.app.dtos.TransactionForm;
import com.andres.course.codex.springboot.app4springapp.app.mappers.TransactionMapper;
import com.andres.course.codex.springboot.app4springapp.app.models.Transaction;
import com.andres.course.codex.springboot.app4springapp.app.repositories.TransactionRepository;

@Service
public class TransactionServiceImpl implements TransactionService {

	private final TransactionRepository repository;
	private final TransactionMapper mapper;

	public TransactionServiceImpl(TransactionRepository repository, TransactionMapper mapper) {
		this.repository = repository;
		this.mapper = mapper;
	}

	@Override
	@Transactional(readOnly = true)
	public List<Transaction> findAll() {
		return repository.findAll(Sort.by(
				Sort.Order.desc("transactionDate"),
				Sort.Order.desc("id")));
	}

	@Override
	@Transactional
	public Transaction save(TransactionForm form) {
		return repository.save(mapper.toEntity(form));
	}

	@Override
	@Transactional
	public void deleteById(Long id) {
		repository.deleteById(id);
	}
}
