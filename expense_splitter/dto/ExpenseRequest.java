package com.sumit.expense_splitter.dto;

import lombok.Data;
import java.util.List;

@Data
public class ExpenseRequest {
    private String description;
    private Double amount;
    private String splitType;
    private Long paidByUserId;
    private List<Long> participantUserIds;

}
