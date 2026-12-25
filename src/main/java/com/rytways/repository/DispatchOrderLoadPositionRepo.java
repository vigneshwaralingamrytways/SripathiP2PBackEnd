package com.rytways.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.DispatchOrderLoadPosition;

@Repository
public interface DispatchOrderLoadPositionRepo extends JpaRepository<DispatchOrderLoadPosition, Long> {

	List<DispatchOrderLoadPosition> findByDispatchOrderDetailsId(Long dispatchOrderDetailsId);

	@Query("SELECT COALESCE(SUM(lp.doQty), 0) " + "FROM DispatchOrderLoadPosition lp "
			+ "JOIN DispatchOrderDetails d ON lp.dispatchOrderDetailsId = d.dispatchOrderDetailsId "
			+ "JOIN DispatchOrderHdr h ON d.dispatchOrderHdrId = h.dispatchOrderHdrId "
			+ "WHERE d.coDetailsId = :coDetailsId " + "AND (h.isInvoiced IS NULL OR UPPER(h.isInvoiced) <> 'YES') "
			+ "AND (h.dispatchStatusId IS NULL OR h.dispatchStatusId <> 400)")
	BigDecimal sumNonInvoicedDoQtyByCoDetailsId(@Param("coDetailsId") Long coDetailsId);
}