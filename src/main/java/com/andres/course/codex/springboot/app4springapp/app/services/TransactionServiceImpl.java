package com.andres.course.codex.springboot.app4springapp.app.services;

import java.util.List;
import java.time.LocalDate;
import java.time.YearMonth;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.andres.course.codex.springboot.app4springapp.app.dtos.TransactionForm;
import com.andres.course.codex.springboot.app4springapp.app.dtos.TransactionSearchCriteria;
import com.andres.course.codex.springboot.app4springapp.app.dtos.TransactionSummary;
import com.andres.course.codex.springboot.app4springapp.app.mappers.TransactionMapper;
import com.andres.course.codex.springboot.app4springapp.app.models.Transaction;
import com.andres.course.codex.springboot.app4springapp.app.models.TransactionType;
import com.andres.course.codex.springboot.app4springapp.app.repositories.TransactionRepository;
import com.andres.course.codex.springboot.app4springapp.app.security.AuthenticatedUserService;

@Service
public class TransactionServiceImpl implements TransactionService {

	private final TransactionRepository repository;
	private final TransactionMapper mapper;
	private final AuthenticatedUserService authenticatedUserService;

	public TransactionServiceImpl(TransactionRepository repository, TransactionMapper mapper,
			AuthenticatedUserService authenticatedUserService) {
		this.repository = repository;
		this.mapper = mapper;
		this.authenticatedUserService = authenticatedUserService;
	}

	@Override
	@Transactional(readOnly = true)
	public List<Transaction> findAll() {
		return repository.findByUser(authenticatedUserService.currentUser(), Sort.by(
				Sort.Order.desc("transactionDate"),
				Sort.Order.desc("id")));
	}

	@Override
	@Transactional(readOnly = true)
	public Page<Transaction> search(TransactionSearchCriteria criteria, Pageable pageable) {
		var currentUser = authenticatedUserService.currentUser();
		if (criteria == null || !criteria.hasFilters()) {
			return repository.findByUser(currentUser, pageable);
		}

		return repository.search(
				currentUser,
				criteria.hasQuery() ? criteria.query() : null,
				criteria.type(),
				criteria.startDate(),
				criteria.endDate(),
				criteria.minAmount(),
				criteria.maxAmount(),
				pageable);
	}

	@Override
	@Transactional(readOnly = true)
	public TransactionSummary monthlySummary() {
		var currentUser = authenticatedUserService.currentUser();
		var currentMonth = YearMonth.now();
		var startDate = currentMonth.atDay(1);
		var endDate = currentMonth.atEndOfMonth();
		return TransactionSummary.of(
				repository.sumAmountByUserAndTypeAndTransactionDateBetween(
						currentUser, TransactionType.INCOME, startDate, endDate),
				repository.sumAmountByUserAndTypeAndTransactionDateBetween(
						currentUser, TransactionType.EXPENSE, startDate, endDate),
				repository.countByUserAndTransactionDateBetween(currentUser, startDate, endDate),
				startDate,
				endDate);
	}

	@Override
	@Transactional(readOnly = true)
	public TransactionSummary overallSummary() {
		var currentUser = authenticatedUserService.currentUser();
		return TransactionSummary.of(
				repository.sumAmountByUserAndType(currentUser, TransactionType.INCOME),
				repository.sumAmountByUserAndType(currentUser, TransactionType.EXPENSE),
				repository.countByUser(currentUser),
				null,
				null);
	}

	@Override
	@Transactional(readOnly = true)
	public TransactionForm findFormById(Long id) {
		return repository.findByIdAndUser(id, authenticatedUserService.currentUser())
				.map(mapper::toForm)
				.orElseThrow();
	}

	@Override
	@Transactional
	public Transaction save(TransactionForm form) {
		var transaction = mapper.toEntity(form);
		transaction.setUser(authenticatedUserService.currentUser());
		return repository.save(transaction);
	}

	@Override
	@Transactional
	public Transaction update(Long id, TransactionForm form) {
		var transaction = repository.findByIdAndUser(id, authenticatedUserService.currentUser()).orElseThrow();
		mapper.updateEntity(form, transaction);
		return repository.save(transaction);
	}

	@Override
	@Transactional
	public void deleteById(Long id) {
		repository.findByIdAndUser(id, authenticatedUserService.currentUser())
				.ifPresent(repository::delete);
	}
}
