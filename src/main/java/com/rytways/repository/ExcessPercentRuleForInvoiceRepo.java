package com.rytways.repository;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.ExcessPercentRuleForInvoice;

@Repository
public interface ExcessPercentRuleForInvoiceRepo extends JpaRepository<ExcessPercentRuleForInvoice, Long> {
//
//	@Query("SELECT r FROM ExcessPercentRuleForInvoice r" + " WHERE :qty >= r.minQty"
//			+ " AND (r.maxQty IS NULL OR :qty <= r.maxQty)" + " ORDER BY r.minQty DESC")
//	Optional<ExcessPercentRuleForInvoice> findMatchingRule(@Param("qty") BigDecimal qty);
	
	@Query("SELECT r FROM ExcessPercentRuleForInvoice r WHERE :qty BETWEEN r.minQty AND r.maxQty")
	Optional<ExcessPercentRuleForInvoice> findMatchingRule(@Param("qty") BigDecimal qty);

}
