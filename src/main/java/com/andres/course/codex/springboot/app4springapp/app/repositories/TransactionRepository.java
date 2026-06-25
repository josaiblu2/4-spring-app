package com.andres.course.codex.springboot.app4springapp.app.repositories;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.andres.course.codex.springboot.app4springapp.app.models.Transaction;
import com.andres.course.codex.springboot.app4springapp.app.models.TransactionType;
import com.andres.course.codex.springboot.app4springapp.app.models.User;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

	List<Transaction> findByUserAndTypeOrderByTransactionDateDesc(User user, TransactionType type);

	List<Transaction> findByUserAndTransactionDateBetweenOrderByTransactionDateDesc(
			User user, LocalDate startDate, LocalDate endDate);

	Page<Transaction> findByUser(User user, Pageable pageable);

	List<Transaction> findByUser(User user, Sort sort);

	Optional<Transaction> findByIdAndUser(Long id, User user);

	long countByUserId(Long userId);

	long countByUser(User user);

	long countByUserAndTransactionDateBetween(User user, LocalDate startDate, LocalDate endDate);

	@Query("""
			select t
			from Transaction t
			where t.user = :user
			  and (:query is null or :query = '' or lower(t.description) like lower(concat('%', :query, '%')))
			  and (:type is null or t.type = :type)
			  and (:startDate is null or t.transactionDate >= :startDate)
			  and (:endDate is null or t.transactionDate <= :endDate)
			  and (:minAmount is null or t.amount >= :minAmount)
			  and (:maxAmount is null or t.amount <= :maxAmount)
			""")
	Page<Transaction> search(
			@Param("user") User user,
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
			where t.user = :user
			  and t.type = :type
			""")
	BigDecimal sumAmountByUserAndType(@Param("user") User user, @Param("type") TransactionType type);

	@Query("""
			select coalesce(sum(t.amount), 0)
			from Transaction t
			where t.user = :user
			  and t.type = :type
			  and t.transactionDate between :startDate and :endDate
			""")
	BigDecimal sumAmountByUserAndTypeAndTransactionDateBetween(
			@Param("user") User user,
			@Param("type") TransactionType type,
			@Param("startDate") LocalDate startDate,
			@Param("endDate") LocalDate endDate);
}
