package com.sumit.expense_splitter.dto;

import lombok.Data;

@Data
public class CreateGroupRequest {
    private String name;
    private String description;
}