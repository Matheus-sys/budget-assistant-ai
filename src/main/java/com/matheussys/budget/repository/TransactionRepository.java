package com.matheussys.budget.repository;

import com.matheussys.budget.domain.Transaction;
import com.matheussys.budget.domain.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findTop20ByOrderByDateDescIdDesc();

    List<Transaction> findByCategoryIgnoreCase(String category);

    @Query("select coalesce(sum(t.amount), 0) from Transaction t where t.type = :type")
    BigDecimal sumByType(@Param("type") TransactionType type);
}
