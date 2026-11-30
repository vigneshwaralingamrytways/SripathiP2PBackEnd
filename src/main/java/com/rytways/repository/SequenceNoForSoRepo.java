package com.rytways.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.SequenceNoForSo;

@Repository
public interface SequenceNoForSoRepo extends JpaRepository<SequenceNoForSo, String>{

	Optional<SequenceNoForSo> findByFinancialYearAndMonth(String financialYear, String monthStr);

//	Optional<SequenceNoForSo>  findByUnitAndMonthAndYear(String unit, String monthStr, String yearStr);

}
