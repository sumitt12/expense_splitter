package com.sumit.expense_splitter.dto;

import lombok.Data;

@Data
public class GroupResponse {
    private Long id;
    private String name;
    private String description;
    private String createdBy;
}