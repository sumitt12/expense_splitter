package com.sumit.expense_splitter.controller;

import com.sumit.expense_splitter.dto.SettlementRequest;
import com.sumit.expense_splitter.entity.Settlement;
import com.sumit.expense_splitter.service.SettlementService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/settlements")
public class SettlementController {

    private final SettlementService settlementService;

    public SettlementController(SettlementService settlementService) {
        this.settlementService = settlementService;
    }

    @PostMapping("/create")
    public Settlement settle(@RequestBody SettlementRequest request) {
        return settlementService.createSettlement(
                request.getPaidByUserId(),
                request.getPaidToUserId(),
                request.getAmount()
        );
    }
}

