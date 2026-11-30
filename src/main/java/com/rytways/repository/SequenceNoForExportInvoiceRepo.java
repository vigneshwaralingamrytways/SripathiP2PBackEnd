package com.rytways.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.OrderSequence;
import com.rytways.model.SequenceNoForExportInvoice;

@Repository
public interface SequenceNoForExportInvoiceRepo extends JpaRepository<SequenceNoForExportInvoice, String>{

	Optional<SequenceNoForExportInvoice> findByFinancialYearAndUnit(String yearStr, String unit);

}
