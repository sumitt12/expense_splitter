package com.sumit.expense_splitter.repository;

import com.sumit.expense_splitter.entity.Settlement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SettlementRepository extends JpaRepository<Settlement, Long> {

}