package com.andres.course.codex.springboot.app4springapp.app.repositories;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
			where (:query is null or :query = '' or lower(t.description) like lower(concat('%', :query, '%')))
			  and (:type is null or t.type = :type)
			  and (:startDate is null or t.transactionDate >= :startDate)
			  and (:endDate is null or t.transactionDate <= :endDate)
			  and (:minAmount is null or t.amount >= :minAmount)
			  and (:maxAmount is null or t.amount <= :maxAmount)
			""")
	Page<Transaction> search(
			@Param("query") String query,
			@Param("type") TransactionType type,
			@Param("startDate") LocalDate startDate,
			@Param("endDate") LocalDate endDate,
			@Param("minAmount") BigDecimal minAmount,
			@Param("maxAmount") BigDecimal maxAmount,
			Pageable pageable);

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
