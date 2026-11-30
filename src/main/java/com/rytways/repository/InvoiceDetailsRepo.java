package com.rytways.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.InvoiceDetail;

@Repository
public interface InvoiceDetailsRepo
		extends JpaRepository<InvoiceDetail, Long>, JpaSpecificationExecutor<InvoiceDetail> {

//	List<InvoiceDetail> findByInvoiceHdr_InvoiceIdIn(Set<Long> invoiceIds);

	List<InvoiceDetail> findByInvoiceHdr_InvoiceId(Long invoiceId);

	List<InvoiceDetail> findByInvoiceHdr_InvoiceIdInOrderByInvoiceHdr_InvoiceIdAsc(Set<Long> invoiceIds);

	List<InvoiceDetail> findByRowId(Long coDetailId);

	// Unit Wise-----------------------------------
	@Query("SELECT cd.unit, " + "SUM(CASE " + "WHEN LOWER(id.modeOfPacking) = 'reel' THEN COALESCE(id.reelWeight, 0.0)"
			+ "WHEN LOWER(id.modeOfPacking) = 'sheet' THEN COALESCE(id.loadedWeight, 0.0) " + "ELSE 0.0 END) "
			+ "FROM InvoiceDetail id " + "INNER JOIN CoDetail cd ON cd.rowId = id.rowId "
			+ "WHERE id.invoiceHdr.statusId <> 50 " + "AND id.invoiceHdr.invoiceDate BETWEEN :startDate AND :endDate "
			+ "AND cd.ccDate > id.invoiceHdr.invoiceDate AND id.invoiceHdr.cloneInvoiceId IS NULL "
			+ "AND id.invoiceHdr.invoiceType ='Order Invoice' " + "GROUP BY cd.unit")
	List<Object[]> getUnitWiseEarlyQty(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

	@Query("SELECT cd.unit, " + "SUM(CASE " + "WHEN LOWER(id.modeOfPacking) = 'reel' THEN COALESCE(id.reelWeight, 0.0) "
			+ "WHEN LOWER(id.modeOfPacking) = 'sheet' THEN COALESCE(id.loadedWeight, 0.0) " + "ELSE 0.0 END) "
			+ "FROM InvoiceDetail id INNER JOIN CoDetail cd ON cd.rowId = id.rowId  "
			+ "WHERE id.invoiceHdr.statusId <> 50 " + "AND cd.ccDate > :endDate "
			+ "AND id.invoiceHdr.cloneInvoiceId IS NULL AND id.invoiceHdr.invoiceType ='Order Invoice' "
			+ "GROUP BY cd.unit")
	List<Object[]> getUnitWiseAdvanceEarlyQty(@Param("endDate") LocalDate endDate);

	@Query("SELECT cd.unit, " + "SUM(CASE " + "WHEN LOWER(id.modeOfPacking) = 'reel' THEN COALESCE(id.reelWeight, 0.0) "
			+ "WHEN LOWER(id.modeOfPacking) = 'sheet' THEN COALESCE(id.loadedWeight, 0.0) " + "ELSE 0.0 END) "
			+ "FROM InvoiceDetail id " + "INNER JOIN CoDetail cd ON cd.rowId = id.rowId "
			+ "WHERE id.invoiceHdr.statusId <> 50 " + "AND id.invoiceHdr.invoiceDate BETWEEN :startDate AND :endDate "
			+ "AND cd.ccDate < id.invoiceHdr.invoiceDate AND id.invoiceHdr.cloneInvoiceId IS NULL AND id.invoiceHdr.invoiceType ='Order Invoice' "
			+ "GROUP BY cd.unit")
	List<Object[]> getUnitWiseLateQty(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

	@Query("SELECT cd.unit, " + "SUM(CASE " + "WHEN LOWER(id.modeOfPacking) = 'reel' THEN COALESCE(id.reelWeight, 0.0) "
			+ "WHEN LOWER(id.modeOfPacking) = 'sheet' THEN COALESCE(id.loadedWeight, 0.0) " + "ELSE 0.0 END) "
			+ "FROM InvoiceDetail id " + "INNER JOIN CoDetail cd ON cd.rowId = id.rowId "
			+ "WHERE id.invoiceHdr.statusId <> 50 " + "AND id.invoiceHdr.invoiceDate BETWEEN :startDate AND :endDate "
			+ "AND id.invoiceHdr.cloneInvoiceId IS NULL " + "AND id.invoiceHdr.invoiceType = 'Order Invoice' "
			+ "GROUP BY cd.unit")
	List<Object[]> getUnitWiseTotalDispatchedQty(@Param("startDate") LocalDate startDate,
			@Param("endDate") LocalDate endDate);

	// Customer Wise--------------------------------------

	@Query("SELECT cm.id, dm.id, " + "SUM(CASE "
			+ "WHEN LOWER(id.modeOfPacking) = 'reel' THEN COALESCE(id.reelWeight, 0.0) "
			+ "WHEN LOWER(id.modeOfPacking) = 'sheet' THEN COALESCE(id.loadedWeight, 0.0) "
			+ "ELSE 0.0 END), dm.customerName, cm.customerName " + "FROM InvoiceDetail id "
			+ "INNER JOIN CoDetail cd ON cd.rowId = id.rowId "
			+ "LEFT JOIN CustomerMaster cm ON cm.id = id.invoiceHdr.customer "
			+ "LEFT JOIN CustomerMaster dm ON dm.id = id.invoiceHdr.dealerDirectCustomer "
			+ "WHERE id.invoiceHdr.statusId <> 50 " + "AND cd.unit = :unit "
			+ "AND id.invoiceHdr.invoiceDate BETWEEN :startDate AND :endDate "
			+ "AND cd.ccDate > id.invoiceHdr.invoiceDate " + "AND id.invoiceHdr.cloneInvoiceId IS NULL "
			+ "AND id.invoiceHdr.invoiceType ='Order Invoice' "
			+ "GROUP BY cm.id, dm.id, dm.customerName, cm.customerName")
	List<Object[]> getUnitAndCustomerWiseEarlyQty(@Param("unit") String unit, @Param("startDate") LocalDate startDate,
			@Param("endDate") LocalDate endDate);

	@Query("SELECT cm.id, dm.id, " + "SUM(CASE "
			+ "WHEN LOWER(id.modeOfPacking) = 'reel' THEN COALESCE(id.reelWeight, 0.0) "
			+ "WHEN LOWER(id.modeOfPacking) = 'sheet' THEN COALESCE(id.loadedWeight, 0.0) "
			+ "ELSE 0.0 END), dm.customerName, cm.customerName " + "FROM InvoiceDetail id "
			+ "INNER JOIN CoDetail cd ON cd.rowId = id.rowId "
			+ "LEFT JOIN CustomerMaster cm ON cm.id = id.invoiceHdr.customer "
			+ "LEFT JOIN CustomerMaster dm ON dm.id = id.invoiceHdr.dealerDirectCustomer "
			+ "WHERE id.invoiceHdr.statusId <> 50 " + "AND cd.unit = :unit " + "AND cd.ccDate > :endDate "
			+ "AND id.invoiceHdr.cloneInvoiceId IS NULL " + "AND id.invoiceHdr.invoiceType ='Order Invoice' "
			+ "GROUP BY cm.id, dm.id, dm.customerName, cm.customerName")
	List<Object[]> getUnitAndCustomerWiseAdvanceEarlyQty(@Param("unit") String unit,
			@Param("endDate") LocalDate endDate);

	@Query("SELECT cm.id, dm.id, " + "SUM(CASE "
			+ "WHEN LOWER(id.modeOfPacking) = 'reel' THEN COALESCE(id.reelWeight, 0.0) "
			+ "WHEN LOWER(id.modeOfPacking) = 'sheet' THEN COALESCE(id.loadedWeight, 0.0) "
			+ "ELSE 0.0 END), dm.customerName, cm.customerName " + "FROM InvoiceDetail id "
			+ "INNER JOIN CoDetail cd ON cd.rowId = id.rowId "
			+ "LEFT JOIN CustomerMaster cm ON cm.id = id.invoiceHdr.customer "
			+ "LEFT JOIN CustomerMaster dm ON dm.id = id.invoiceHdr.dealerDirectCustomer "
			+ "WHERE id.invoiceHdr.statusId <> 50 " + "AND cd.unit = :unit "
			+ "AND id.invoiceHdr.invoiceDate BETWEEN :startDate AND :endDate "
			+ "AND cd.ccDate < id.invoiceHdr.invoiceDate " + "AND id.invoiceHdr.cloneInvoiceId IS NULL "
			+ "AND id.invoiceHdr.invoiceType ='Order Invoice' "
			+ "GROUP BY cm.id, dm.id, dm.customerName, cm.customerName")
	List<Object[]> getUnitAndCustomerWiseLateQty(@Param("unit") String unit, @Param("startDate") LocalDate startDate,
			@Param("endDate") LocalDate endDate);

	@Query("SELECT cm.id, dm.id, " + "SUM(CASE "
			+ "WHEN LOWER(id.modeOfPacking) = 'reel' THEN COALESCE(id.reelWeight, 0.0) "
			+ "WHEN LOWER(id.modeOfPacking) = 'sheet' THEN COALESCE(id.loadedWeight, 0.0) "
			+ "ELSE 0.0 END), dm.customerName, cm.customerName " + "FROM InvoiceDetail id "
			+ "INNER JOIN CoDetail cd ON cd.rowId = id.rowId "
			+ "LEFT JOIN CustomerMaster cm ON cm.id = id.invoiceHdr.customer "
			+ "LEFT JOIN CustomerMaster dm ON dm.id = id.invoiceHdr.dealerDirectCustomer "
			+ "WHERE id.invoiceHdr.statusId <> 50 " + "AND cd.unit = :unit "
			+ "AND id.invoiceHdr.invoiceDate BETWEEN :startDate AND :endDate "
			+ "AND id.invoiceHdr.cloneInvoiceId IS NULL " + "AND id.invoiceHdr.invoiceType ='Order Invoice' "
			+ "GROUP BY cm.id, dm.id, dm.customerName, cm.customerName")
	List<Object[]> getUnitAndCustomerWiseTotalDispatchedQty(@Param("unit") String unit,
			@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

	// Product-----------------------------

	@Query(value = "SELECT " + "id.product_id AS productId, " + "pc.quality AS productName, " + "SUM(CASE "
			+ "WHEN LOWER(id.mode_of_packing) = 'reel' THEN IFNULL(id.reel_weight,0.0) "
			+ "WHEN LOWER(id.mode_of_packing) = 'sheet' THEN IFNULL(id.loaded_weight,0.0) "
			+ "ELSE 0.0 END) AS earlyQty " + "FROM invoice_detail id "
			+ "INNER JOIN co_detail cd ON cd.row_id = id.row_id "
			+ "INNER JOIN invoice_hdr ih ON ih.invoice_id = id.invoice_id "
			+ "INNER JOIN product_catalog pc ON pc.id = id.product_id " + "WHERE ih.status_id != 50 "
			+ "AND cd.unit = :unit " + "AND (:customerId IS NULL OR ih.customer = :customerId) "
			+ "AND (:dealerId IS NULL OR ih.dealer_direct_customer = :dealerId) "
			+ "AND ih.invoice_date BETWEEN :startDate AND :endDate "
			+ "AND ih.invoice_date < cd.cc_date AND ih.clone_invoice_id IS NULL "
			+ "AND ih.invoice_type ='Order Invoice' " + "GROUP BY id.product_id, pc.quality "
			+ "ORDER BY pc.quality", nativeQuery = true)
	List<Object[]> getUnitAndProductWiseEarlyQty(@Param("unit") String unit, @Param("customerId") Long customerId,
			@Param("dealerId") Long dealerId, @Param("startDate") LocalDate startDate,
			@Param("endDate") LocalDate endDate);

	@Query(value = "SELECT " + "id.product_id AS productId, " + "pc.quality AS productName, " + "SUM(CASE "
			+ "WHEN LOWER(id.mode_of_packing) = 'reel' THEN IFNULL(id.reel_weight,0.0) "
			+ "WHEN LOWER(id.mode_of_packing) = 'sheet' THEN IFNULL(id.loaded_weight,0.0) "
			+ "ELSE 0.0 END) AS advEarlyQty " + "FROM invoice_detail id "
			+ "INNER JOIN co_detail cd ON cd.row_id = id.row_id "
			+ "INNER JOIN invoice_hdr ih ON ih.invoice_id = id.invoice_id "
			+ "INNER JOIN product_catalog pc ON pc.id = id.product_id " + "WHERE ih.status_id != 50 "
			+ "AND cd.unit = :unit " + "AND (:customerId IS NULL OR ih.customer = :customerId) "
			+ "AND (:dealerId IS NULL OR ih.dealer_direct_customer = :dealerId) " + "AND cd.cc_date > :endDate "
			+ "AND ih.clone_invoice_id IS NULL AND ih.invoice_type ='Order Invoice' "
			+ "GROUP BY id.product_id, pc.quality " + "ORDER BY pc.quality", nativeQuery = true)
	List<Object[]> getUnitAndProductWiseAdvanceEarlyQty(@Param("unit") String unit,
			@Param("customerId") Long customerId, @Param("dealerId") Long dealerId,
			@Param("endDate") LocalDate endDate);

	@Query(value = "SELECT " + "id.product_id AS productId, " + "pc.quality AS productName, " + "SUM(CASE "
			+ "WHEN LOWER(id.mode_of_packing) = 'reel' THEN IFNULL(id.reel_weight,0.0) "
			+ "WHEN LOWER(id.mode_of_packing) = 'sheet' THEN IFNULL(id.loaded_weight,0.0) "
			+ "ELSE 0.0 END) AS LateQty " + "FROM invoice_detail id "
			+ "INNER JOIN co_detail cd ON cd.row_id = id.row_id "
			+ "INNER JOIN invoice_hdr ih ON ih.invoice_id = id.invoice_id "
			+ "INNER JOIN product_catalog pc ON pc.id = id.product_id " + "WHERE ih.status_id != 50 "
			+ "AND cd.unit = :unit " + "AND (:customerId IS NULL OR ih.customer = :customerId) "
			+ "AND (:dealerId IS NULL OR ih.dealer_direct_customer = :dealerId) "
			+ "AND ih.invoice_date BETWEEN :startDate AND :endDate "
			+ "AND ih.invoice_date > cd.cc_date AND ih.clone_invoice_id IS NULL "
			+ "AND ih.invoice_type ='Order Invoice' " + "GROUP BY id.product_id, pc.quality "
			+ "ORDER BY pc.quality", nativeQuery = true)
	List<Object[]> getUnitAndProductWiseLateQty(@Param("unit") String unit, @Param("customerId") Long customerId,
			@Param("dealerId") Long dealerId, @Param("startDate") LocalDate startDate,
			@Param("endDate") LocalDate endDate);

	@Query(value = "SELECT " + "id.product_id AS productId, " + "pc.quality AS productName, " + "SUM(CASE "
			+ "WHEN LOWER(id.mode_of_packing) = 'reel' THEN IFNULL(id.reel_weight,0.0) "
			+ "WHEN LOWER(id.mode_of_packing) = 'sheet' THEN IFNULL(id.loaded_weight,0.0) "
			+ "ELSE 0.0 END) AS dispatchedQty " + "FROM invoice_detail id "
			+ "INNER JOIN co_detail cd ON cd.row_id = id.row_id "
			+ "INNER JOIN invoice_hdr ih ON ih.invoice_id = id.invoice_id "
			+ "INNER JOIN product_catalog pc ON pc.id = id.product_id " + "WHERE ih.status_id != 50 "
			+ "AND cd.unit = :unit " + "AND (:customerId IS NULL OR ih.customer = :customerId) "
			+ "AND (:dealerId IS NULL OR ih.dealer_direct_customer = :dealerId) "
			+ "AND ih.invoice_date BETWEEN :startDate AND :endDate AND ih.clone_invoice_id IS NULL "
			+ "AND ih.invoice_type ='Order Invoice' " + "GROUP BY id.product_id, pc.quality "
			+ "ORDER BY pc.quality", nativeQuery = true)
	List<Object[]> getUnitAndProductWiseTotalDispatchedQty(@Param("unit") String unit,
			@Param("customerId") Long customerId, @Param("dealerId") Long dealerId,
			@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

}
