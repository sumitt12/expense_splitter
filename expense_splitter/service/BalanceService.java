package com.sumit.expense_splitter.service;

import com.sumit.expense_splitter.entity.*;
import com.sumit.expense_splitter.repository.*;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class BalanceService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseShareRepository expenseShareRepository;
    private final SettlementRepository settlementRepository;

    public BalanceService(ExpenseRepository expenseRepository, ExpenseShareRepository expenseShareRepository, SettlementRepository settlementRepository) {
        this.expenseRepository = expenseRepository;
        this.expenseShareRepository = expenseShareRepository;
        this.settlementRepository = settlementRepository;
    }

    public Map<Long, Double> calculateBalances() {
        Map<Long, Double> balances = new HashMap<>();

        //Every user starts with zero balance
        List<Expense> expenses = expenseRepository.findAll();

        //Add amount paid
        for (Expense expense : expenses) {
            Long payerId = expense.getPaidBy().getId();
            balances.put(payerId, balances.getOrDefault(payerId, 0.0) + expense.getAmount());
        }

        //Subtract each user's share
        List<ExpenseShare> shares = expenseShareRepository.findAll();
        for (ExpenseShare share : shares) {
            Long userId = share.getUser().getId();
            balances.put(userId, balances.getOrDefault(userId, 0.0) - share.getShareAmount());
        }

        //Apply settlements (optional)
        List<Settlement> settlements = settlementRepository.findAll();
        for (Settlement s : settlements) {
            balances.put(s.getPayer().getId(), balances.getOrDefault(s.getPayer().getId(), 0.0) - s.getAmount());
            balances.put(s.getReceiver().getId(), balances.getOrDefault(s.getReceiver().getId(), 0.0) + s.getAmount());
        }
        return balances;
    }
}