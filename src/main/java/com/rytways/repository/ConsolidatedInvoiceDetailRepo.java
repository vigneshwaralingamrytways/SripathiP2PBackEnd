package com.rytways.repository;

import java.math.BigDecimal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.rytways.model.ConsolidatedInvoiceDetail;

@Repository
public interface ConsolidatedInvoiceDetailRepo extends JpaRepository<ConsolidatedInvoiceDetail, Long> {

	void deleteByMonthAndYear(Integer month, Integer year);

	@Query("SELECT COALESCE(SUM(s.totalQty), 0) FROM ConsolidatedInvoiceDetail s " + "WHERE s.customer = :customer "
			+ "AND s.dealerDirectCustomer = :dealerDirectCustomer " + "AND s.month =:month AND s.year =:year")
	BigDecimal getMonthlyQty(Long customer, Long dealerDirectCustomer, Integer month, Integer year);
}
