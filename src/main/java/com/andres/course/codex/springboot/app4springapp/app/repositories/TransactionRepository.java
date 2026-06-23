package com.andres.course.codex.springboot.app4springapp.app.repositories;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.andres.course.codex.springboot.app4springapp.app.models.Transaction;
import com.andres.course.codex.springboot.app4springapp.app.models.TransactionType;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

	List<Transaction> findByTypeOrderByTransactionDateDesc(TransactionType type);

	List<Transaction> findByTransactionDateBetweenOrderByTransactionDateDesc(LocalDate startDate, LocalDate endDate);

	@Query("""
			select t
			from Transaction t
			where lower(t.description) like lower(concat('%', :description, '%'))
			order by t.transactionDate desc
			""")
	List<Transaction> searchByDescription(@Param("description") String description);

	@Query("""
			select coalesce(sum(t.amount), 0)
			from Transaction t
			where t.type = :type
			""")
	BigDecimal sumAmountByType(@Param("type") TransactionType type);

	@Query("""
			select coalesce(sum(t.amount), 0)
			from Transaction t
			where t.type = :type
			  and t.transactionDate between :startDate and :endDate
			""")
	BigDecimal sumAmountByTypeAndTransactionDateBetween(
			@Param("type") TransactionType type,
			@Param("startDate") LocalDate startDate,
			@Param("endDate") LocalDate endDate);
}
