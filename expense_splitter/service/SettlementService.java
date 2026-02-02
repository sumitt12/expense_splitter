package com.sumit.expense_splitter.service;

import com.sumit.expense_splitter.entity.*;
import com.sumit.expense_splitter.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SettlementService {

    private final SettlementRepository settlementRepository;
    private final UserRepository userRepository;
    private final ExpenseShareRepository expenseShareRepository;
    private final AuditLogService auditLogService;

    public SettlementService(
            SettlementRepository settlementRepository,
            UserRepository userRepository,
            ExpenseShareRepository expenseShareRepository,
            AuditLogService auditLogService
    ) {
        this.settlementRepository = settlementRepository;
        this.userRepository = userRepository;
        this.expenseShareRepository = expenseShareRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public Settlement createSettlement(Long paidById, Long paidToId, Double amount) {

        User paidBy = userRepository.findById(paidById)
                .orElseThrow(() -> new RuntimeException("PaidBy user not found"));

        User paidTo = userRepository.findById(paidToId)
                .orElseThrow(() -> new RuntimeException("PaidTo user not found"));

        Settlement settlement = new Settlement();
        settlement.setPayer(paidBy);
        settlement.setReceiver(paidTo);
        settlement.setAmount(amount);

        Settlement savedSettlement = settlementRepository.save(settlement);

        List<ExpenseShare> unpaidShares =
                expenseShareRepository.findUnpaidShares(paidById, paidToId);

        double remaining = amount;

        for (ExpenseShare share : unpaidShares) {
            if (remaining <= 0) break;

            if (share.getShareAmount() <= remaining) {
                remaining -= share.getShareAmount();
                share.setPaid(true);
            }
        }

        expenseShareRepository.saveAll(unpaidShares);

        //AUDIT LOG
        auditLogService.logAction(
                paidBy.getId(),
                "SETTLEMENT_CREATED",
                "Paid " + amount + " to " + paidTo.getEmail()
        );

        return savedSettlement;
    }
}
