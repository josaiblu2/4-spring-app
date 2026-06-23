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
}
