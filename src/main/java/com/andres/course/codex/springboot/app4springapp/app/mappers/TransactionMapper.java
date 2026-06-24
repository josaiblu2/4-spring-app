package com.andres.course.codex.springboot.app4springapp.app.mappers;

import org.springframework.stereotype.Component;

import com.andres.course.codex.springboot.app4springapp.app.dtos.TransactionForm;
import com.andres.course.codex.springboot.app4springapp.app.models.Transaction;

@Component
public class TransactionMapper {

	public Transaction toEntity(TransactionForm form) {
		return new Transaction(
				form.description(),
				form.type(),
				form.amount(),
				form.transactionDate());
	}

	public TransactionForm toForm(Transaction transaction) {
		return new TransactionForm(
				transaction.getDescription(),
				transaction.getType(),
				transaction.getAmount(),
				transaction.getTransactionDate());
	}

	public void updateEntity(TransactionForm form, Transaction transaction) {
		transaction.setDescription(form.description());
		transaction.setType(form.type());
		transaction.setAmount(form.amount());
		transaction.setTransactionDate(form.transactionDate());
	}
}
