package com.rytways.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.OrderSequenceForCo;

@Repository
public interface SequenceNoForCoRepo extends JpaRepository<OrderSequenceForCo, String>{

	Optional<OrderSequenceForCo> findByFinancialYearAndMonth(String financialYear, String monthStr);
//	Optional<OrderSequenceForCo> findByFinancialYearAndMonthAndIsNoteBook(String financialYear, String monthStr, String isNoteBook);
}
