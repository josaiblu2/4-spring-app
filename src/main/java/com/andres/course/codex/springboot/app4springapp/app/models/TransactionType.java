package com.andres.course.codex.springboot.app4springapp.app.models;

public enum TransactionType {

	INCOME("Ingreso"),
	EXPENSE("Egreso");

	private final String label;

	TransactionType(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}
}
