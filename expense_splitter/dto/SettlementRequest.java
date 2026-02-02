package com.sumit.expense_splitter.dto;

import lombok.Data;

@Data
public class SettlementRequest {
    private Long paidByUserId;
    private Long paidToUserId;
    private Double amount;
}

