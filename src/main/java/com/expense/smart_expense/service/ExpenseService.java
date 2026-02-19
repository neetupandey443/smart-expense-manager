package com.expense.smart_expense.service;

import com.expense.smart_expense.entity.Expense;
import com.expense.smart_expense.entity.User;
import com.expense.smart_expense.repository.ExpenseRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    public List<Expense> getUserExpenses(User user) {
        return expenseRepository.findByUser(user);
    }

    public Expense saveExpense(Expense expense, User user) {
        expense.setUser(user);
        expense.setDate(LocalDate.now());
        return expenseRepository.save(expense);
    }

    public void deleteExpense(Long id) {
        expenseRepository.deleteById(id);
    }
}
