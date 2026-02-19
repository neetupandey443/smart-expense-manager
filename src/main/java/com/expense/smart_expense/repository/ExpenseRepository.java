package com.expense.smart_expense.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.expense.smart_expense.entity.Expense;
import com.expense.smart_expense.entity.User;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;
import java.util.List;

import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    
    Page<Expense> findByUser(User user, Pageable pageable);

    List<Expense> findByUser(User user);

    // ✅ Total Expense of logged in user
    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.user = ?1")
    Double getTotalExpense(User user);

    // ✅ Monthly Expense of logged in user
    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.user = ?1 AND MONTH(e.date) = MONTH(CURRENT_DATE)")
    Double getMonthlyExpense(User user);

    // ✅ Category wise Expense of logged in user
    @Query("SELECT e.category, SUM(e.amount) FROM Expense e WHERE e.user = :user GROUP BY e.category")
List<Object[]> getCategoryWiseExpense(@Param("user") User user);

List<Expense> findByUserAndDateBetween(
        User user,
        LocalDate start,
        LocalDate end);
}


