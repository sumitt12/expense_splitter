package com.sumit.expense_splitter.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "expenses")
@Data
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String description;
    private Double amount;
    private String splitType; // EQUAL, EXACT, PERCENTAGE

    @ManyToOne
    @JoinColumn(name = "paid_by")
    private User paidBy;

    @OneToMany(mappedBy = "expense", cascade = CascadeType.ALL)
    @ToString.Exclude
    private List<ExpenseShare> shares;

    private LocalDateTime createdAt = LocalDateTime.now();

}