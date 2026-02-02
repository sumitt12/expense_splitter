package com.sumit.expense_splitter.service;

import com.sumit.expense_splitter.entity.*;
import com.sumit.expense_splitter.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseShareRepository expenseShareRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public ExpenseService(
            ExpenseRepository expenseRepository,
            ExpenseShareRepository expenseShareRepository,
            UserRepository userRepository,
            AuditLogService auditLogService
    ) {
        this.expenseRepository = expenseRepository;
        this.expenseShareRepository = expenseShareRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public Expense createExpense(
            String description,
            Double amount,
            String splitType,
            Long paidByUserId,
            List<Long> participantUserIds
    ) {

        // 1. Fetch paid-by user
        User paidBy = userRepository.findById(paidByUserId)
                .orElseThrow(() -> new IllegalArgumentException("PaidBy user not found."));

        // 2. Fetch participants
        List<User> participants = participantUserIds.stream()
                .map(id -> userRepository.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Participant user with ID " + id + " not found."
                        )))
                .collect(Collectors.toList());

        // 3. Create expense
        Expense expense = new Expense();
        expense.setDescription(description);
        expense.setAmount(amount);
        expense.setSplitType(splitType);
        expense.setPaidBy(paidBy);

        // 4. Create shares
        double share = amount / participants.size();
        List<ExpenseShare> shares = participants.stream()
                .map(user -> {
                    ExpenseShare shareEntry = new ExpenseShare();
                    shareEntry.setExpense(expense);
                    shareEntry.setUser(user);
                    shareEntry.setShareAmount(share);
                    return shareEntry;
                })
                .collect(Collectors.toList());

        expense.setShares(shares);

        // 5. Save expense
        Expense savedExpense = expenseRepository.save(expense);

        //AUDIT LOG
        auditLogService.logAction(
                paidByUserId,
                "EXPENSE_CREATED",
                "Expense '" + description + "' created with amount " + amount +
                        ", splitType=" + splitType +
                        ", participants=" + participantUserIds
        );

        return savedExpense;
    }
}
