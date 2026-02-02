package com.sumit.expense_splitter.controller;

import com.sumit.expense_splitter.dto.ExpenseRequest;
import com.sumit.expense_splitter.entity.Expense;
import com.sumit.expense_splitter.service.ExpenseService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping("/add")
    public Expense addExpense(@RequestBody ExpenseRequest request) {
        return expenseService.createExpense(
                request.getDescription(),
                request.getAmount(),
                request.getSplitType(),
                request.getPaidByUserId(),
                request.getParticipantUserIds()
        );
    }
}
