package com.rytways.repository;

import java.math.BigDecimal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.rytways.model.CustomerInvoiceCreditNote;

public interface CustomerInvoiceCreditNoteRepo extends JpaRepository<CustomerInvoiceCreditNote, Long> {

	void deleteByCustomerIdAndDealerIdAndMonthAndYear(Long customerId, Long dealerId, int month, int year);

	@Query("SELECT COALESCE(SUM(c.discountAmount), 0) " + "FROM CustomerInvoiceCreditNote c " + "WHERE "
			+ "((:dealerId IS NOT NULL AND c.dealerId = :dealerId) "
			+ " AND (:customerId IS NOT NULL AND c.customerId = :customerId)) " + "AND c.invoiceId = :invoiceId "
			+ "AND c.itemId = :itemId " + "AND c.month = :month " + "AND c.year = :year")
	BigDecimal getCreditNoteDiscount(@Param("dealerId") Long dealerId, @Param("customerId") Long customerId,
			@Param("invoiceId") Long invoiceId, @Param("itemId") Long itemId, @Param("month") int month,
			@Param("year") int year);

}
