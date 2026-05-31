package com.pharma.opd.controller;

import com.pharma.opd.model.Expense;
import com.pharma.opd.repository.ExpenseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/accounting")
public class AccountingController {
    @Autowired
    private ExpenseRepository expenseRepository;

    @GetMapping("/expenses")
    public String expenses(Model model) {
        model.addAttribute("expenses", expenseRepository.findByOrderByExpenseDateDesc());
        model.addAttribute("expense", new Expense());
        return "expense_list";
    }

    @PostMapping("/expenses/save")
    public String saveExpense(@ModelAttribute Expense expense) {
        expenseRepository.save(expense);
        return "redirect:/accounting/expenses";
    }
}
