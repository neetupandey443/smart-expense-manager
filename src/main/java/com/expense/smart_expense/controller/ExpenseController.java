package com.expense.smart_expense.controller;

import com.expense.smart_expense.entity.Expense;
import com.expense.smart_expense.entity.User;
import com.expense.smart_expense.repository.ExpenseRepository;
import com.expense.smart_expense.repository.UserRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.util.List;
import java.security.Principal;

import jakarta.servlet.http.HttpServletResponse;

import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

@Controller
public class ExpenseController {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;

    public ExpenseController(ExpenseRepository expenseRepository,
                             UserRepository userRepository) {
        this.expenseRepository = expenseRepository;
        this.userRepository = userRepository;
    }

    // ✅ Get Logged In User
    private User getLoggedInUser() {
        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();
        return userRepository
                .findByUsername(auth.getName())
                .orElse(null);
    }

    // ✅ Home Page with Pagination
    @GetMapping("/")
    public String viewHomePage(
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        User user = getLoggedInUser();

        Page<Expense> expensePage =
                expenseRepository.findByUser(
                        user,
                        PageRequest.of(page, 5)
                );

        model.addAttribute("expenses",
                expensePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages",
                expensePage.getTotalPages());
        model.addAttribute("username",
                user.getUsername());

        return "index";
    }

    // ✅ Date Filter
    @GetMapping("/filter")
    public String filterByDate(
            @RequestParam String start,
            @RequestParam String end,
            Model model,
            Principal principal) {

        LocalDate startDate = LocalDate.parse(start);
        LocalDate endDate = LocalDate.parse(end);

        User user = userRepository
                .findByUsername(principal.getName())
                .orElseThrow();

        List<Expense> expenses =
                expenseRepository
                        .findByUserAndDateBetween(
                                user,
                                startDate,
                                endDate
                        );

        model.addAttribute("expenses", expenses);
        model.addAttribute("username",
                user.getUsername());

        return "index";
    }

    // ✅ Save Expense
    @PostMapping("/save")
    public String saveExpense(
            @ModelAttribute Expense expense) {

        User user = getLoggedInUser();

        expense.setUser(user);
        expense.setDate(LocalDate.now());

        expenseRepository.save(expense);

        return "redirect:/";
    }

    // ✅ Delete Expense
    @PostMapping("/delete/{id}")
    public String deleteExpense(
            @PathVariable Long id) {

        expenseRepository.deleteById(id);

        return "redirect:/";
    }

    // ✅ Dashboard
    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        User user = getLoggedInUser();

        Double total =
                expenseRepository.getTotalExpense(user);

        Double monthly =
                expenseRepository.getMonthlyExpense(user);

        List<Object[]> categoryData =
                expenseRepository.getCategoryWiseExpense(user);

        model.addAttribute("total",
                total != null ? total : 0);
        model.addAttribute("monthly",
                monthly != null ? monthly : 0);
        model.addAttribute("categoryData",
                categoryData);
        model.addAttribute("username",
                user.getUsername());

        return "dashboard";
    }

    // ✅ Export to Excel
    @GetMapping("/export")
    public void exportToExcel(
            HttpServletResponse response,
            Principal principal) throws Exception {

        User user = userRepository
                .findByUsername(principal.getName())
                .orElseThrow();

        List<Expense> expenses =
                expenseRepository.findByUser(user);

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet =
                workbook.createSheet("Expenses");

        // Header Row
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Title");
        header.createCell(1).setCellValue("Amount");
        header.createCell(2).setCellValue("Category");
        header.createCell(3).setCellValue("Date");

        int rowCount = 1;

        for (Expense expense : expenses) {
            Row row =
                    sheet.createRow(rowCount++);
            row.createCell(0)
                    .setCellValue(expense.getTitle());
            row.createCell(1)
                    .setCellValue(expense.getAmount());
            row.createCell(2)
                    .setCellValue(expense.getCategory());
            row.createCell(3)
                    .setCellValue(
                            expense.getDate().toString()
                    );
        }

        response.setContentType(
                "application/octet-stream");

        response.setHeader(
                "Content-Disposition",
                "attachment; filename=expenses.xlsx"
        );

        workbook.write(response.getOutputStream());
        workbook.close();
    }
    @GetMapping("/edit/{id}")
public String editExpense(@PathVariable Long id, Model model) {

    Expense expense = expenseRepository.findById(id).orElseThrow();

    model.addAttribute("expense", expense);

    return "edit";
}

@PostMapping("/update")
public String updateExpense(@ModelAttribute Expense expense) {

    User user = getLoggedInUser();
    expense.setUser(user);

    expenseRepository.save(expense);

    return "redirect:/";
}




}
