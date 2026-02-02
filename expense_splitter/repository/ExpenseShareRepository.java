package com.sumit.expense_splitter.repository;

import com.sumit.expense_splitter.entity.ExpenseShare;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

@Repository
public interface ExpenseShareRepository extends JpaRepository<ExpenseShare, Long> {
    @Query("""
        SELECT es FROM ExpenseShare es
        WHERE es.user.id = :paidById
          AND es.expense.paidBy.id = :paidToId
          AND es.paid = false
    """)
    List<ExpenseShare> findUnpaidShares(
            @Param("paidById") Long paidById,
            @Param("paidToId") Long paidToId
    );
}
