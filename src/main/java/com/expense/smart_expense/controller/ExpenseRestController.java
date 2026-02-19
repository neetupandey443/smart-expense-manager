package com.expense.smart_expense.controller;

import com.expense.smart_expense.entity.Expense;
import com.expense.smart_expense.entity.User;
import com.expense.smart_expense.repository.UserRepository;
import com.expense.smart_expense.service.ExpenseService;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ExpenseRestController {

    private final ExpenseService expenseService;
    private final UserRepository userRepository;

    public ExpenseRestController(ExpenseService expenseService,
                                 UserRepository userRepository) {
        this.expenseService = expenseService;
        this.userRepository = userRepository;
    }

    // ✅ Test Endpoint
    @GetMapping("/test")
    public String test() {
        return "JWT Working Successfully!";
    }

    // ✅ Get All Expenses of Logged In User
    @GetMapping("/expenses")
    public List<Expense> getExpenses() {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        String username = auth.getName();

        User user = userRepository
                .findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return expenseService.getUserExpenses(user);
    }

    // ✅ Add Expense
    @PostMapping("/expenses")
    public Expense addExpense(@RequestBody Expense expense) {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        String username = auth.getName();

        User user = userRepository
                .findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return expenseService.saveExpense(expense, user);
    }

    // ✅ Delete Expense
    @DeleteMapping("/expenses/{id}")
    public String deleteExpense(@PathVariable Long id) {

        expenseService.deleteExpense(id);

        return "Expense deleted successfully!";
    }
}
