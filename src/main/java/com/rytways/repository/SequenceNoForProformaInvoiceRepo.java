package com.rytways.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.SequenceNoForProformaInvoice;

@Repository
public interface SequenceNoForProformaInvoiceRepo extends JpaRepository<SequenceNoForProformaInvoice,Long>{

	Optional<SequenceNoForProformaInvoice> findByFinancialYearAndUnit(String yearStr,String unit);

}
