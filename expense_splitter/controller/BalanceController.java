package com.sumit.expense_splitter.controller;

import com.sumit.expense_splitter.service.BalanceService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/balances")
public class BalanceController {

    private final BalanceService balanceService;

    public BalanceController(BalanceService balanceService) {
        this.balanceService = balanceService;
    }

    @GetMapping("/all")
    public Map<Long, Double> getAllBalances() {
        return balanceService.calculateBalances();
    }
}