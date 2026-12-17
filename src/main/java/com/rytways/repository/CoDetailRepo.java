package com.rytways.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.CoDetail;

@Repository
public interface CoDetailRepo extends JpaRepository<CoDetail, Long>, JpaSpecificationExecutor<CoDetail> {

	List<CoDetail> findByCoHdr_RowIdIn(Set<Long> coHdrIds);

	@Query("SELECT COALESCE(SUM(c.quantity), 0) " + "FROM CoDetail c "
			+ "WHERE c.unit = :unit AND (:fromDate IS NULL OR c.coHdr.purchaseDate >= :fromDate) AND (:toDate IS NULL OR c.coHdr.purchaseDate <= :toDate) ")
	Double findTotalBookedByUnit(@Param("unit") String unit, @Param("fromDate") LocalDate fromDate,
			@Param("toDate") LocalDate toDate);

	@Query("SELECT c.productQuality,COALESCE(SUM(c.quantity), 0) " + "FROM CoDetail c "
			+ "WHERE c.unit = :unit AND (:fromDate IS NULL OR c.coHdr.purchaseDate >= :fromDate) AND (:toDate IS NULL OR c.coHdr.purchaseDate <= :toDate) GROUP BY c.productQuality")
	List<Object[]> findTotalBookedByUnitGroupByProduct(@Param("unit") String unit,
			@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);

	@Query("SELECT c.gsm,COALESCE(SUM(c.quantity), 0) " + "FROM CoDetail c "
			+ "WHERE c.unit = :unit AND UPPER(c.productQuality) =UPPER(:productQuality) AND (:fromDate IS NULL OR c.coHdr.purchaseDate >= :fromDate) AND (:toDate IS NULL OR c.coHdr.purchaseDate <= :toDate) GROUP BY c.gsm")
	List<Object[]> findTotalBookedByUnitAndQualityGroupByGsm(@Param("unit") String unit,
			@Param("productQuality") String productQuality, @Param("fromDate") LocalDate fromDate,
			@Param("toDate") LocalDate toDate);

	@Query("SELECT c.sizeA, c.sizeB, COALESCE(SUM(c.quantity), 0) " + "FROM CoDetail c "
			+ "WHERE c.unit = :unit AND UPPER(c.productQuality) = UPPER(:productQuality) AND c.gsm = :gsm AND "
			+ "(:fromDate IS NULL OR c.coHdr.purchaseDate >= :fromDate) AND (:toDate IS NULL OR c.coHdr.purchaseDate"
			+ " <= :toDate) GROUP BY c.sizeA, c.sizeB")
	List<Object[]> findTotalBookedByUnitAndQualityAndGsmGroupBySizeAAndSizeB(@Param("unit") String unit,
			@Param("productQuality") String productQuality, @Param("gsm") BigDecimal gsm,
			@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);

//	@Query(value = "SELECT d.order_id, SUM(c.quantity) " + "FROM co_detail c "
//			+ "JOIN co_hdr d ON d.row_id = c.co_hdr_id " + "WHERE c.unit = :unit AND d.purchase_date BETWEEN :fromDate "
//			+ "AND :toDate GROUP BY d.order_id", nativeQuery = true)
//	List<Object[]> findTotalBookedByUnitAndCustomer(@Param("unit") String unit, @Param("fromDate") LocalDate fromDate,
//			@Param("toDate") LocalDate toDate);
	@Query(value = "SELECT cm.customer_name, SUM(c.quantity) " + "FROM co_detail c "
			+ "JOIN co_hdr d ON d.row_id = c.co_hdr_id "
			+ "JOIN customer_master cm ON d.dealer_direct_customer = cm.id "
			+ "WHERE c.unit IN :units AND d.purchase_date BETWEEN :fromDate "
			+ "AND :toDate AND d.order_status_id != 5 GROUP BY cm.customer_name", nativeQuery = true)
	List<Object[]> findTotalBookedByUnitAndCustomer(@Param("units") List<String> units,
			@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);

	@Query("SELECT c.coHdr.orderId, SUM(c.quantity), p.quality "
			+ "FROM CoDetail c JOIN ProductCatalog p ON c.productId = p.id "
			+ "WHERE c.unit IN :units AND c.coHdr.purchaseDate BETWEEN :fromDate AND :toDate "
			+ "GROUP BY c.coHdr.orderId, p.quality")
	List<Object[]> getBookedByProductAndCustomer(@Param("units") List<String> units,
			@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);

//	@Query(value = "SELECT d.order_id, SUM(c.quantity) " + "FROM co_detail c "
//			+ "JOIN co_hdr d ON d.row_id = c.co_hdr_id "
//			+ "JOIN customer_master cm ON d.dealer_direct_customer = cm.id " + "WHERE c.unit IN :units "
//			+ "AND d.purchase_date BETWEEN :fromDate AND :toDate " + "AND cm.customer_name = :customerName "
//			+ "GROUP BY d.order_id", nativeQuery = true)
//	List<Object[]> findTotalBookedByUnitAndCustomer(@Param("units") List<String> units,
//			@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate,
//			@Param("customerName") String customerName);
	@Query(value = "SELECT p.quality, SUM(c.quantity) " + "FROM co_detail c "
			+ "JOIN co_hdr d ON d.row_id = c.co_hdr_id "
			+ "JOIN customer_master cm ON d.dealer_direct_customer = cm.id "
			+ "JOIN product_catalog p ON c.product_id = p.id " + "WHERE c.unit IN :units "
			+ "AND d.purchase_date BETWEEN :fromDate AND :toDate "
			+ "AND (:customerName IS NULL OR cm.customer_name = :customerName) "
			+ "GROUP BY p.quality", nativeQuery = true)
	List<Object[]> findTotalBookedByUnitAndCustomer(@Param("units") List<String> units,
			@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate,
			@Param("customerName") String customerName);

//	@Query(value = "SELECT d.order_id, SUM(c.quantity) " + "FROM co_detail c "
//			+ "JOIN co_hdr d ON d.row_id = c.co_hdr_id "
//			+ "JOIN customer_master cm ON d.dealer_direct_customer = cm.id " 
//			+ "JOIN product_catalog p ON c.product_id = p.id " 
//			+ "WHERE c.unit IN :units "
//			+ "AND d.purchase_date BETWEEN :fromDate AND :toDate " + "AND cm.customer_name = :customerName "
//			+ "AND p.quality =:quality GROUP BY d.order_id", nativeQuery = true)
//	List<Object[]> findTotalBookedByUnitAndCustomer(@Param("units") List<String> units,
//			@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate,
//			@Param("customerName") String customerName,@Param("quality") String quality);
	@Query(value = "SELECT c.gsm, SUM(c.quantity) " + "FROM co_detail c " + "JOIN co_hdr d ON d.row_id = c.co_hdr_id "
			+ "JOIN customer_master cm ON d.dealer_direct_customer = cm.id "
			+ "JOIN product_catalog p ON c.product_id = p.id " + "WHERE c.unit IN :units "
			+ "AND d.purchase_date BETWEEN :fromDate AND :toDate "
			+ "AND (:customerName IS NULL OR cm.customer_name = :customerName) "
			+ "AND p.quality =:quality GROUP BY c.gsm", nativeQuery = true)
	List<Object[]> findTotalBookedByUnitAndCustomer(@Param("units") List<String> units,
			@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate,
			@Param("customerName") String customerName, @Param("quality") String quality);

	@Query(value = "SELECT SUM(c.quantity) " + "FROM co_detail c " + "JOIN co_hdr d ON d.row_id = c.co_hdr_id "
			+ "WHERE c.unit= :unit AND d.purchase_date BETWEEN :fromDate " + "AND :toDate"
			+ "  AND d.order_status_id != 5", nativeQuery = true)
	BigDecimal findTotalBookedByUnitAndCustomer(@Param("unit") String unit, @Param("fromDate") LocalDate fromDate,
			@Param("toDate") LocalDate toDate);

	@Query(value = "SELECT p.quality, SUM(c.quantity) " + "FROM co_detail c "
			+ "JOIN co_hdr d ON d.row_id = c.co_hdr_id " + "JOIN product_catalog p ON c.product_id = p.id "
			+ "WHERE c.unit= :unit AND d.purchase_date BETWEEN :fromDate "
			+ "AND :toDate Group By p.quality", nativeQuery = true)
	List<Object[]> findTotalBookedByUnitAndProduct(@Param("unit") String unit, @Param("fromDate") LocalDate fromDate,
			@Param("toDate") LocalDate toDate);

	@Query(value = "SELECT c.gsm, SUM(c.quantity) " + "FROM co_detail c " + "JOIN co_hdr d ON d.row_id = c.co_hdr_id "
			+ "JOIN product_catalog p ON c.product_id = p.id "
			+ "WHERE c.unit= :unit AND d.purchase_date BETWEEN :fromDate "
			+ "AND :toDate AND p.quality =:product Group By c.gsm", nativeQuery = true)
	List<Object[]> findTotalBookedByUnitAndProductAndGsm(@Param("unit") String unit,
			@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate, @Param("product") String product);

	@Query(value = "SELECT c.sizeA,c.sizeB, SUM(c.quantity) " + "FROM co_detail c "
			+ "JOIN co_hdr d ON d.row_id = c.co_hdr_id " + "JOIN product_catalog p ON c.product_id = p.id "
			+ "WHERE c.unit= :unit AND d.purchase_date BETWEEN :fromDate "
			+ "AND :toDate AND p.quality =:product AND c.gsm=:gsm Group By c.sizeA,c.sizeB", nativeQuery = true)
	List<Object[]> findTotalBookedByUnitAndProductAndGsmAndSize(@Param("unit") String unit,
			@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate, @Param("product") String product,
			@Param("gsm") BigDecimal gsm);

	@Query(value = "SELECT c.sizeA,c.sizeB, SUM(c.quantity) " + "FROM co_detail c "
			+ "JOIN co_hdr d ON d.row_id = c.co_hdr_id "
			+ "JOIN customer_master cm ON d.dealer_direct_customer = cm.id "
			+ "JOIN product_catalog p ON c.product_id = p.id " + "WHERE c.unit IN :units "
			+ "AND d.purchase_date BETWEEN :fromDate AND :toDate "
			+ "AND (:customerName IS NULL OR cm.customer_name = :customerName) "
			+ "AND p.quality =:quality AND c.gsm =:gsm AND d.order_status_id != 5 GROUP BY c.sizeA,c.sizeB", nativeQuery = true)
	List<Object[]> findTotalBookedByUnitAndCustomer(@Param("units") List<String> units,
			@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate,
			@Param("customerName") String customerName, @Param("quality") String quality, @Param("gsm") BigDecimal gsm);

	@Query(value = "SELECT SUM(c.quantity) " + "FROM co_detail c " + "JOIN co_hdr d ON d.row_id = c.co_hdr_id "
			+ "JOIN customer_master cm ON cm.id = d.dealer_direct_customer "
			+ "WHERE c.unit IN :units AND d.purchase_date BETWEEN :fromDate "
			+ "AND :toDate AND cm.region=:region AND d.order_status_id != 5", nativeQuery = true)
	BigDecimal findTotalBookedByRegionAndUnit(@Param("region") String region, @Param("units") List<String> units,
			@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);

	@Query(value = "SELECT p.quality, SUM(c.quantity) " + "FROM co_detail c "
			+ "JOIN co_hdr d ON d.row_id = c.co_hdr_id "
			+ "JOIN customer_master cm ON d.dealer_direct_customer = cm.id "
			+ "JOIN product_catalog p ON c.product_id = p.id " + "WHERE c.unit IN :units "
			+ "AND d.purchase_date BETWEEN :fromDate AND :toDate "
			+ "AND (:customerName IS NULL OR cm.customer_name = :customerName) "
			+ "AND (:region IS NULL OR cm.region = :region)  AND d.order_status_id !=5 "
			+ "GROUP BY p.quality", nativeQuery = true)
	List<Object[]> findTotalBookedByUnitAndCustomerAndRegion(@Param("units") List<String> units,
			@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate,
			@Param("customerName") String customerName, @Param("region") String region);

	@Query(value = "SELECT c.gsm, SUM(c.quantity) " + "FROM co_detail c " + "JOIN co_hdr d ON d.row_id = c.co_hdr_id "
			+ "JOIN customer_master cm ON d.dealer_direct_customer = cm.id "
			+ "JOIN product_catalog p ON c.product_id = p.id " + "WHERE c.unit IN :units "
			+ "AND d.purchase_date BETWEEN :fromDate AND :toDate "
			+ "AND (:customerName IS NULL OR cm.customer_name = :customerName) "
			+ "AND (:region IS NULL OR cm.region = :region) "
			+ "AND p.quality =:quality AND d.order_status_id != 5 GROUP BY c.gsm", nativeQuery = true)
	List<Object[]> findTotalBookedByUnitRegionAndCustomer(@Param("units") List<String> units,
			@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate,
			@Param("customerName") String customerName, @Param("quality") String quality,
			@Param("region") String region);

	@Query(value = "SELECT d.* FROM co_detail d " + "JOIN co_hdr h ON d.co_hdr_id = h.row_id "
			+ "WHERE h.customer = :customer " + "AND h.dealer_direct_customer = :dealer "
			+ "AND h.product_category_id = :productCategoryId", nativeQuery = true)
	List<CoDetail> findByCoHdrsByCustomers(@Param("dealer") Long dealer, @Param("customer") Long customer,
			@Param("productCategoryId") Long productCategoryId);

//	@Query(value = "SELECT " + "d.product_quality, d.gsm, d.sizea, d.sizeb, " + "SUM(d.quantity) AS total_quantity, "
//			+ "SUM(d.std_price) AS total_std_price, h.order_id, SUM(d.ream_weight) AS total_ream_weight, h.purchase_date "
//			+ "FROM co_detail d " + "JOIN co_hdr h ON d.co_hdr_id = h.row_id " + "WHERE h.customer = :customer "
//			+ "AND h.dealer_direct_customer = :dealer "
//			+ "AND h.product_category_id = :productCategoryId AND d.status ='Open' "
//			+ "GROUP BY d.product_quality, d.gsm, d.sizea, d.sizeb,h.order_id, h.purchase_date", nativeQuery = true)
//	List<Object[]> findByCoHdrsByCustomer(@Param("dealer") Long dealer, @Param("customer") Long customer,
//			@Param("productCategoryId") Long productCategoryId);

	@Query(value = "SELECT d.* " + "FROM co_detail d " + "JOIN co_hdr h ON d.co_hdr_id = h.row_id "
			+ "WHERE h.customer = :customer " + "AND h.dealer_direct_customer = :dealer "
			+ "AND h.product_category_id = :productCategoryId AND (h.order_status_id = 4 "
			+ "|| h.order_status_id = 7) " + "AND d.status IS NOT NULL  "
//			+" AND h.order_type ='Export' "
			+ "AND TRIM(d.status) <> ''", nativeQuery = true)
	List<CoDetail> findOpenCoDetails(@Param("dealer") Long dealer, @Param("customer") Long customer,
			@Param("productCategoryId") Long productCategoryId);

	@Query(value = "SELECT d.* " + "FROM co_detail d " + "JOIN co_hdr h ON d.co_hdr_id = h.row_id "
			+ "WHERE h.customer = :customer " + "AND h.dealer_direct_customer = :dealer "
			+ "AND h.product_category_id = :productCategoryId AND (h.order_status_id = 4 "
			+ "|| h.order_status_id = 7) " + "AND d.status IS NOT NULL  "
			+ " AND h.order_type in ('Export-SEZ','Export-MRH')  " + "AND TRIM(d.status) <> ''", nativeQuery = true)
	List<CoDetail> findOpenCoDetailsForExp(@Param("dealer") Long dealer, @Param("customer") Long customer,
			@Param("productCategoryId") Long productCategoryId);

	@Query("SELECT COALESCE(SUM(cd.invoicedQty), 0) " + "FROM CoDetail cd "
			+ "WHERE cd.proformaInvoiceDetailId = :proformaDetailId")
	BigDecimal sumInvoicedQtyByProformaDetailId(@Param("proformaDetailId") Long proformaDetailId);

	List<CoDetail> findByProformaInvoiceDetailId(Long proformaInvoiceDetailId);

	List<CoDetail> findByCoHdr_rowId(Long rowId);

	List<CoDetail> findByCoHdr_OrderType(String orderType);

	List<CoDetail> findByCoHdr_OrderTypeAndCoHdr_PurchaseDateBetween(String orderType, LocalDate lastMonth,
			LocalDate today);

//	@Query("SELECT " + "h.soNo, " + "cd.itemCode, " + "cd.quantity, " + "cd.gsm, " + "cd.sizeA, " + "cd.sizeB, "
//			+ "cd.ccDate, " + "cd.modeOfPacking, " + "cd.productId, " + "h.customer, " + "h.dealerDirectCustomer, "
//			+ "h.billTo, " + "h.orderId, " + "h.purchaseDate, " + "h.poNumber, " + "h.deliveryAddress, cd.unit "
//			+ "FROM CoDetail cd " + "LEFT JOIN SoDetail d ON d.coDetId = cd.rowId " + "LEFT JOIN d.soHdr h ")
//	List<Object[]> findRequiredData();
	@Query("SELECT " + "h.soNo, " + "cd.itemCode, " + "cd.quantity, " + "cd.gsm, " + "cd.sizeA, " + "cd.sizeB, "
			+ "cd.ccDate, " + "cd.modeOfPacking, " + "cd.productId, " + "ch.customer, " + "ch.dealerDirectCustomer, "
			+ "ch.billTo, " + "ch.orderId, " + "ch.purchaseDate, " + "ch.poNumber, " + "ch.deliveryAddress, "
			+ "cd.unit, cd.rowId, cd.status " + "FROM CoDetail cd "
			+ "LEFT JOIN cd.coHdr ch  on ch.rowId = cd.coHdr.rowId " + "LEFT JOIN SoDetail d ON d.coDetId = cd.rowId "
			+ "LEFT JOIN d.soHdr h on h.rowId = d.soHdr.rowId " + "Where ch.orderStatusId Not in (0,5)")
	List<Object[]> findRequiredData();

	@Query("SELECT COALESCE(SUM(cd.quantity), 0) " + "FROM CoDetail cd "
			+ "WHERE cd.unit = :unit AND cd.ccDate =:ccDate")
	BigDecimal findOverallQtyByUnitAndCCDate(String unit, LocalDate ccDate);

	@Query("SELECT c.purchaseDate, c.dealerDirectCustomer, c.customer, cd.unit, "
			+ "SUM(cd.quantity), SUM(cd.invoicedQty) "
			+ "FROM CoDetail cd INNER JOIN CoHdr c ON c.rowId = cd.coHdr.rowId "
			+ "WHERE c.purchaseDate BETWEEN :startDate AND :endDate "
			+ "GROUP BY c.purchaseDate, c.dealerDirectCustomer,c.customer, cd.unit")
	List<Object[]> getBookedAndInvoicedQty(LocalDate startDate, LocalDate endDate);

//	@Modifying
//	@Transactional
//	@Query("UPDATE CoDetail c " + "SET c.invoicedQty = :invoicedQty," + " c.balanceQty = c.quantity, "
//			+ "c.status = :status " + "WHERE c.rowId IN :ids")
//	void bulkUpdateInvoiceQty(@Param("ids") Set<Long> ids, @Param("invoicedQty") BigDecimal invoicedQty,
//			@Param("status") String status);

	// ----------------------------------------For Dispatch
	// Report-------------------------------------------------------------
//	@Query(value = "SELECT " + "    cd.unit, " + "    SUM(cd.quantity) AS dispatchdoQty, "
//			+ "    SUM(IFNULL(inv.earlyQty, 0)) AS earlyQty, " + "    SUM(IFNULL(inv.onTimeQty, 0)) AS onTimeQty, "
//			+ "    SUM(IFNULL(inv.lateQty, 0)) AS lateQty, "
//			+ "    SUM(IFNULL(inv.totalDispatchedQty, 0)) AS totalDispatchedQty, "
//			+ "    SUM(GREATEST(cd.quantity - IFNULL(inv.totalDispatchedQty, 0),0)) AS pendingQty "
//			+ "FROM co_detail cd " + "INNER JOIN co_hdr ch ON ch.row_id = cd.co_hdr_id " + "LEFT JOIN ( "
//			+ "    SELECT " + "        id.row_id, "
//			+ "        SUM(CASE WHEN ih.invoice_date < cd1.cc_date THEN IFNULL(id.invoiced_qty,0) ELSE 0 END) AS earlyQty, "
//			+ "        SUM(CASE WHEN ih.invoice_date = cd1.cc_date THEN IFNULL(id.invoiced_qty,0) ELSE 0 END) AS onTimeQty, "
//			+ "        SUM(CASE WHEN ih.invoice_date > cd1.cc_date THEN IFNULL(id.invoiced_qty,0) ELSE 0 END) AS lateQty, "
//			+ "        SUM(IFNULL(id.invoiced_qty,0)) AS totalDispatchedQty " + "    FROM invoice_detail id "
//			+ "    INNER JOIN invoice_hdr ih ON ih.invoice_id = id.invoice_id AND ih.status_id != 50 "
//			+ "    INNER JOIN co_detail cd1 ON cd1.row_id = id.row_id " + "    GROUP BY id.row_id "
//			+ ") inv ON inv.row_id = cd.row_id " + "WHERE ch.order_status_id != 5  AND ch.order_type = 'Domestic' "
//			+ "AND COALESCE(cd.status,'') != 'Cancelled' " + "AND cd.cc_date BETWEEN :fromDate AND :toDate "
//			+ "GROUP BY cd.unit " + "ORDER BY cd.unit", nativeQuery = true)
//	List<Object[]> getUnitWiseDispatch(@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);

	// Dispatch Plan Qty
	@Query(value = "SELECT " + " cd.unit, " + " SUM(cd.quantity) AS dispatchdoQty, "
			+ " SUM(IFNULL(inv.earlyQty,0)) AS earlyQty, " + " SUM(IFNULL(inv.onTimeQty,0)) AS onTimeQty, "
			+ " SUM(IFNULL(inv.lateQty,0)) AS lateQty, "
			+ " SUM(IFNULL(inv.totalDispatchedQty,0)) AS totalDispatchedQty " + "FROM co_detail cd "
			+ "INNER JOIN co_hdr ch ON ch.row_id = cd.co_hdr_id " + "LEFT JOIN ( " + "    SELECT "
			+ "        id.row_id, "
			+ "        SUM(CASE WHEN ih.invoice_date < cd1.cc_date THEN IFNULL(id.invoiced_qty,0) ELSE 0 END) AS earlyQty, "
			+ "        SUM(CASE WHEN ih.invoice_date = cd1.cc_date THEN IFNULL(id.invoiced_qty,0) ELSE 0 END) AS onTimeQty, "
			+ "        SUM(CASE WHEN ih.invoice_date > cd1.cc_date THEN IFNULL(id.invoiced_qty,0) ELSE 0 END) AS lateQty, "
			+ "        SUM(IFNULL(id.invoiced_qty,0)) AS totalDispatchedQty " + "    FROM invoice_detail id "
			+ "    INNER JOIN invoice_hdr ih ON ih.invoice_id = id.invoice_id " + "    AND ih.status_id != 50 "
			+ "    INNER JOIN co_detail cd1 ON cd1.row_id = id.row_id " + "    GROUP BY id.row_id "
			+ ") inv ON inv.row_id = cd.row_id " + "WHERE ch.order_status_id != 5 " + "AND ch.order_type = 'Domestic' "
			+ "AND COALESCE(cd.status,'') != 'Cancelled' " + "AND cd.cc_date BETWEEN :fromDate AND :toDate "
			+ "GROUP BY cd.unit " + "ORDER BY cd.unit", nativeQuery = true)
	List<Object[]> getUnitWiseDispatch(@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);

	// Pending Qty
	@Query(value = "SELECT " + " cd.unit, "
			+ " SUM(GREATEST(cd.quantity - IFNULL(inv.totalDispatchedQty,0),0)) AS pendingQty " + "FROM co_detail cd "
			+ "INNER JOIN co_hdr ch ON ch.row_id = cd.co_hdr_id " + "LEFT JOIN ( " + "    SELECT "
			+ "        id.row_id, " + "        SUM(IFNULL(id.invoiced_qty,0)) AS totalDispatchedQty "
			+ "    FROM invoice_detail id " + "    INNER JOIN invoice_hdr ih ON ih.invoice_id = id.invoice_id "
			+ "    AND ih.status_id != 50 " + "    GROUP BY id.row_id " + ") inv ON inv.row_id = cd.row_id "
			+ "WHERE ch.order_status_id != 5 " + "AND ch.order_type = 'Domestic' "
			+ "AND COALESCE(cd.status,'') != 'Cancelled' AND COALESCE(cd.status,'') != 'Closed' "
			+ "AND cd.cc_date BETWEEN :monthStartDate AND :toDate " + "GROUP BY cd.unit", nativeQuery = true)
	List<Object[]> getUnitWisePendingQty(@Param("monthStartDate") LocalDate monthStartDate,
			@Param("toDate") LocalDate toDate);

//	// BackLog Qty old
//	@Query(value = "SELECT " + " cd.unit, "
//			+ " SUM(GREATEST(cd.quantity - IFNULL(inv.totalDispatchedQty,0),0)) AS backlogQty " + "FROM co_detail cd "
//			+ "INNER JOIN co_hdr ch ON ch.row_id = cd.co_hdr_id " + "LEFT JOIN ( " + "    SELECT "
//			+ "        id.row_id, " + "        SUM(IFNULL(id.invoiced_qty,0)) AS totalDispatchedQty "
//			+ "    FROM invoice_detail id " + "    INNER JOIN invoice_hdr ih ON ih.invoice_id = id.invoice_id "
//			+ "    AND ih.status_id != 50   AND ih.status_id != 10 AND ih.company_id = 1" + "    GROUP BY id.row_id " + ") inv ON inv.row_id = cd.row_id "
//			+ "WHERE ch.order_status_id != 5 " + "AND ch.order_type = 'Domestic' "
//			+ "AND COALESCE(cd.status,'') != 'Cancelled' AND COALESCE(cd.status,'') != 'Closed' "
//			+ "AND cd.cc_date BETWEEN :monthStartDate AND :backlogEndDate " + "GROUP BY cd.unit", nativeQuery = true)
//	List<Object[]> getUnitWiseBackLogQty(@Param("monthStartDate") LocalDate monthStartDate,
//			@Param("backlogEndDate") LocalDate backlogEndDate);

	// // BackLog Qty
	@Query(value = "SELECT " + " cd.unit, " + " SUM(IFNULL(cd.balance_qty, 0)) AS backlogQty " + "FROM co_detail cd "
			+ "INNER JOIN  co_hdr ch ON ch.row_id = cd.co_hdr_id " + "WHERE ch.order_type = 'Domestic' "
			+ "AND ch.order_status_id IN (4, 6, 7) " + "AND COALESCE(cd.status,'') != 'Cancelled' "
			+ "AND COALESCE(cd.status,'') != 'Closed'  AND COALESCE(cd.status,'') = 'Open' "
			+ "AND ch.company_id = 1  AND cd.balance_qty > 0 "
			+ "AND cd.cc_date BETWEEN :monthStartDate AND :backlogEndDate " + "GROUP BY cd.unit", nativeQuery = true)
	List<Object[]> getUnitWiseBackLogQty(@Param("monthStartDate") LocalDate monthStartDate,
			@Param("backlogEndDate") LocalDate backlogEndDate);
//	@Query(value = "SELECT " + "    ch.customer AS customerId, " + "    ch.dealer_direct_customer AS dealerId, "
//			+ "    dealer.customer_name AS dealerName, " + "    cust.customer_name AS customerName, "
//			+ "    SUM(cd.quantity) AS dispatchdoQty, " + "    SUM(IFNULL(inv.earlyQty, 0)) AS earlyQty, "
//			+ "    SUM(IFNULL(inv.onTimeQty, 0)) AS onTimeQty, " + "    SUM(IFNULL(inv.lateQty, 0)) AS lateQty, "
//			+ "    SUM(IFNULL(inv.totalDispatchedQty, 0)) AS totalDispatchedQty, "
//			+ "    SUM(GREATEST(cd.quantity - IFNULL(inv.totalDispatchedQty, 0),0)) AS pendingQty "
//			+ "FROM co_detail cd " + "INNER JOIN co_hdr ch ON ch.row_id = cd.co_hdr_id "
//			+ "LEFT JOIN customer_master cust ON cust.id = ch.customer "
//			+ "LEFT JOIN customer_master dealer ON dealer.id = ch.dealer_direct_customer " + "LEFT JOIN ( "
//			+ "    SELECT " + "        id.row_id, "
//			+ "        SUM(CASE WHEN ih.invoice_date < cd1.cc_date THEN IFNULL(id.invoiced_qty,0) ELSE 0 END) AS earlyQty, "
//			+ "        SUM(CASE WHEN ih.invoice_date = cd1.cc_date THEN IFNULL(id.invoiced_qty,0) ELSE 0 END) AS onTimeQty, "
//			+ "        SUM(CASE WHEN ih.invoice_date > cd1.cc_date THEN IFNULL(id.invoiced_qty,0) ELSE 0 END) AS lateQty, "
//			+ "        SUM(IFNULL(id.invoiced_qty,0)) AS totalDispatchedQty " + "    FROM invoice_detail id "
//			+ "    INNER JOIN invoice_hdr ih ON ih.invoice_id = id.invoice_id AND ih.status_id != 50 "
//			+ "    INNER JOIN co_detail cd1 ON cd1.row_id = id.row_id " + "    GROUP BY id.row_id "
//			+ ") inv ON inv.row_id = cd.row_id " + "WHERE ch.order_status_id != 5  AND ch.order_type = 'Domestic' "
//			+ "AND COALESCE(cd.status,'') != 'Cancelled' " + "AND cd.unit = :unit "
//			+ "AND cd.cc_date BETWEEN :fromDate AND :toDate " + "GROUP BY " + "    ch.customer, "
//			+ "    ch.dealer_direct_customer, " + "    cust.customer_name, " + "    dealer.customer_name "
//			+ "ORDER BY cust.customer_name", nativeQuery = true)
//	List<Object[]> getCustomerUnitWiseDispatch(@Param("unit") String unit, @Param("fromDate") LocalDate fromDate,
//			@Param("toDate") LocalDate toDate);

	// Dispatch Plan
	@Query(value = "SELECT " + "    ch.customer AS customerId, " + "    ch.dealer_direct_customer AS dealerId, "
			+ "    dealer.customer_name AS dealerName, " + "    cust.customer_name AS customerName, "
			+ "    SUM(cd.quantity) AS dispatchdoQty, " + "    SUM(IFNULL(inv.earlyQty, 0)) AS earlyQty, "
			+ "    SUM(IFNULL(inv.onTimeQty, 0)) AS onTimeQty, " + "    SUM(IFNULL(inv.lateQty, 0)) AS lateQty, "
			+ "    SUM(IFNULL(inv.totalDispatchedQty, 0)) AS totalDispatchedQty " + "FROM co_detail cd "
			+ "INNER JOIN co_hdr ch ON ch.row_id = cd.co_hdr_id "
			+ "LEFT JOIN customer_master cust ON cust.id = ch.customer "
			+ "LEFT JOIN customer_master dealer ON dealer.id = ch.dealer_direct_customer " + "LEFT JOIN ( "
			+ "    SELECT " + "        id.row_id, "
			+ "        SUM(CASE WHEN ih.invoice_date < cd1.cc_date THEN IFNULL(id.invoiced_qty,0) ELSE 0 END) AS earlyQty, "
			+ "        SUM(CASE WHEN ih.invoice_date = cd1.cc_date THEN IFNULL(id.invoiced_qty,0) ELSE 0 END) AS onTimeQty, "
			+ "        SUM(CASE WHEN ih.invoice_date > cd1.cc_date THEN IFNULL(id.invoiced_qty,0) ELSE 0 END) AS lateQty, "
			+ "        SUM(IFNULL(id.invoiced_qty,0)) AS totalDispatchedQty " + "    FROM invoice_detail id "
			+ "    INNER JOIN invoice_hdr ih ON ih.invoice_id = id.invoice_id AND ih.status_id != 50 "
			+ "    INNER JOIN co_detail cd1 ON cd1.row_id = id.row_id " + "    GROUP BY id.row_id "
			+ ") inv ON inv.row_id = cd.row_id " + "WHERE ch.order_status_id != 5  AND ch.order_type = 'Domestic' "
			+ "AND COALESCE(cd.status,'') != 'Cancelled' " + "AND cd.unit = :unit "
			+ "AND cd.cc_date BETWEEN :fromDate AND :toDate " + "GROUP BY " + "    ch.customer, "
			+ "    ch.dealer_direct_customer, " + "    cust.customer_name, " + "    dealer.customer_name "
			+ "ORDER BY cust.customer_name", nativeQuery = true)
	List<Object[]> getCustomerUnitWiseDispatch(@Param("unit") String unit, @Param("fromDate") LocalDate fromDate,
			@Param("toDate") LocalDate toDate);

	// Pending Qty
	@Query(value = "SELECT " + " ch.customer AS customerId, " + " ch.dealer_direct_customer AS dealerId, "
			+ " SUM(GREATEST(cd.quantity - IFNULL(inv.totalDispatchedQty,0),0)) AS pendingQty, "
			+ " dealer.customer_name AS dealerName, " + "    cust.customer_name AS customerName " + "FROM co_detail cd "
			+ "INNER JOIN co_hdr ch ON ch.row_id = cd.co_hdr_id "
			+ "LEFT JOIN customer_master cust ON cust.id = ch.customer "
			+ "LEFT JOIN customer_master dealer ON dealer.id = ch.dealer_direct_customer " + "LEFT JOIN ( "
			+ "   SELECT id.row_id, " + "          SUM(IFNULL(id.invoiced_qty,0)) totalDispatchedQty "
			+ "   FROM invoice_detail id " + "   INNER JOIN invoice_hdr ih ON ih.invoice_id = id.invoice_id "
			+ "   AND ih.status_id != 50 " + "   GROUP BY id.row_id " + ") inv ON inv.row_id = cd.row_id "
			+ "WHERE ch.order_status_id != 5 " + "AND ch.order_type='Domestic' "
			+ "AND COALESCE(cd.status,'') != 'Cancelled' AND COALESCE(cd.status,'') != 'Closed' "
			+ "AND cd.unit = :unit " + "AND cd.cc_date BETWEEN :monthStartDate AND :toDate "
			+ "GROUP BY ch.customer,ch.dealer_direct_customer HAVING SUM(GREATEST(cd.quantity - IFNULL(inv.totalDispatchedQty,0),0)) > 0", nativeQuery = true)
	List<Object[]> getUnitWiseCustomerPendingQty(@Param("unit") String unit,
			@Param("monthStartDate") LocalDate monthStartDate, @Param("toDate") LocalDate toDate);

	// Back Log Qty
	@Query(value = "SELECT " + " ch.customer AS customerId, " + " ch.dealer_direct_customer AS dealerId, "
			+ " SUM(GREATEST(cd.quantity - IFNULL(inv.totalDispatchedQty,0),0)) AS backlogQty, "
			+ " dealer.customer_name AS dealerName, " + "    cust.customer_name AS customerName " + "FROM co_detail cd "
			+ "INNER JOIN co_hdr ch ON ch.row_id = cd.co_hdr_id "
			+ "LEFT JOIN customer_master cust ON cust.id = ch.customer "
			+ "LEFT JOIN customer_master dealer ON dealer.id = ch.dealer_direct_customer " + "LEFT JOIN ( "
			+ "   SELECT id.row_id, " + "          SUM(IFNULL(id.invoiced_qty,0)) totalDispatchedQty "
			+ "   FROM invoice_detail id " + "   INNER JOIN invoice_hdr ih ON ih.invoice_id = id.invoice_id "
			+ "   AND ih.status_id != 50 " + "   GROUP BY id.row_id " + ") inv ON inv.row_id = cd.row_id "
			+ "WHERE ch.order_status_id != 5 " + "AND ch.order_type='Domestic' "
			+ "AND COALESCE(cd.status,'') != 'Cancelled' AND COALESCE(cd.status,'') != 'Closed' "
			+ "AND cd.unit = :unit " + "AND cd.cc_date BETWEEN :monthStartDate AND :backlogEndDate "
			+ "GROUP BY ch.customer,ch.dealer_direct_customer HAVING SUM(GREATEST(cd.quantity - IFNULL(inv.totalDispatchedQty,0),0)) > 0", nativeQuery = true)
	List<Object[]> getUnitWiseCustomerBacklogQty(@Param("unit") String unit,
			@Param("monthStartDate") LocalDate monthStartDate, @Param("backlogEndDate") LocalDate backlogEndDate);

//	@Query(value = "SELECT " + " cd.product_id AS productId, " + " pc.quality AS productName, "
//			+ " SUM(cd.quantity) AS dispatchdoQty, " + " SUM(IFNULL(inv.earlyQty, 0)) AS earlyQty, "
//			+ " SUM(IFNULL(inv.onTimeQty, 0)) AS onTimeQty, " + " SUM(IFNULL(inv.lateQty, 0)) AS lateQty, "
//			+ " SUM(IFNULL(inv.totalDispatchedQty, 0)) AS totalDispatchedQty, "
//			+ " SUM(GREATEST(cd.quantity - IFNULL(inv.totalDispatchedQty, 0),0)) AS pendingQty " + "FROM co_detail cd "
//			+ "INNER JOIN co_hdr ch ON ch.row_id = cd.co_hdr_id "
//			+ "INNER JOIN product_catalog pc ON pc.id = cd.product_id " + "LEFT JOIN ( " + "    SELECT "
//			+ "        id.row_id, "
//			+ "        SUM(CASE WHEN ih.invoice_date < cd1.cc_date THEN IFNULL(id.invoiced_qty,0) ELSE 0 END) AS earlyQty, "
//			+ "        SUM(CASE WHEN ih.invoice_date = cd1.cc_date THEN IFNULL(id.invoiced_qty,0) ELSE 0 END) AS onTimeQty, "
//			+ "        SUM(CASE WHEN ih.invoice_date > cd1.cc_date THEN IFNULL(id.invoiced_qty,0) ELSE 0 END) AS lateQty, "
//			+ "        SUM(IFNULL(id.invoiced_qty,0)) AS totalDispatchedQty " + "    FROM invoice_detail id "
//			+ "    INNER JOIN invoice_hdr ih ON ih.invoice_id = id.invoice_id AND ih.status_id != 50 "
//			+ "    INNER JOIN co_detail cd1 ON cd1.row_id = id.row_id " + "    GROUP BY id.row_id "
//			+ ") inv ON inv.row_id = cd.row_id " + "WHERE ch.order_status_id != 5 AND ch.order_type = 'Domestic' "
//			+ "AND COALESCE(cd.status,'') != 'Cancelled' " + "AND cd.unit = :unit "
//			+ "AND (:customerId IS NULL OR ch.customer = :customerId) "
//			+ "AND (:dealerId IS NULL OR ch.dealer_direct_customer = :dealerId) "
//			+ "AND cd.cc_date BETWEEN :fromDate AND :toDate " + "GROUP BY cd.product_id, pc.quality "
//			+ "ORDER BY pc.quality", nativeQuery = true)
//	List<Object[]> getProductWiseDispatch(@Param("unit") String unit, @Param("customerId") Long customerId,
//			@Param("dealerId") Long dealerId, @Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);

	// Dispatch Plan
	@Query(value = "SELECT " + " cd.product_id AS productId, " + " pc.quality AS productName, "
			+ " SUM(cd.quantity) AS dispatchdoQty, " + " SUM(IFNULL(inv.earlyQty, 0)) AS earlyQty, "
			+ " SUM(IFNULL(inv.onTimeQty, 0)) AS onTimeQty, " + " SUM(IFNULL(inv.lateQty, 0)) AS lateQty, "
			+ " SUM(IFNULL(inv.totalDispatchedQty, 0)) AS totalDispatchedQty " + "FROM co_detail cd "
			+ "INNER JOIN co_hdr ch ON ch.row_id = cd.co_hdr_id "
			+ "INNER JOIN product_catalog pc ON pc.id = cd.product_id " + "LEFT JOIN ( " + "    SELECT "
			+ "        id.row_id, "
			+ "        SUM(CASE WHEN ih.invoice_date < cd1.cc_date THEN IFNULL(id.invoiced_qty,0) ELSE 0 END) AS earlyQty, "
			+ "        SUM(CASE WHEN ih.invoice_date = cd1.cc_date THEN IFNULL(id.invoiced_qty,0) ELSE 0 END) AS onTimeQty, "
			+ "        SUM(CASE WHEN ih.invoice_date > cd1.cc_date THEN IFNULL(id.invoiced_qty,0) ELSE 0 END) AS lateQty, "
			+ "        SUM(IFNULL(id.invoiced_qty,0)) AS totalDispatchedQty " + "    FROM invoice_detail id "
			+ "    INNER JOIN invoice_hdr ih ON ih.invoice_id = id.invoice_id AND ih.status_id != 50 "
			+ "    INNER JOIN co_detail cd1 ON cd1.row_id = id.row_id " + "    GROUP BY id.row_id "
			+ ") inv ON inv.row_id = cd.row_id " + "WHERE ch.order_status_id != 5 AND ch.order_type = 'Domestic' "
			+ "AND COALESCE(cd.status,'') != 'Cancelled' " + "AND cd.unit = :unit "
			+ "AND (:customerId IS NULL OR ch.customer = :customerId) "
			+ "AND (:dealerId IS NULL OR ch.dealer_direct_customer = :dealerId) "
			+ "AND cd.cc_date BETWEEN :fromDate AND :toDate " + "GROUP BY cd.product_id, pc.quality "
			+ "ORDER BY pc.quality", nativeQuery = true)
	List<Object[]> getProductWiseDispatch(@Param("unit") String unit, @Param("customerId") Long customerId,
			@Param("dealerId") Long dealerId, @Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);

	// Pending Qty
	@Query(value = "SELECT " + " cd.product_id AS productId, "
			+ " SUM(GREATEST(cd.quantity - IFNULL(inv.totalDispatchedQty, 0), 0)) AS pendingQty,pc.quality AS productName "
			+ "FROM co_detail cd " + "INNER JOIN co_hdr ch ON ch.row_id = cd.co_hdr_id "
			+ "INNER JOIN product_catalog pc ON pc.id = cd.product_id " + "LEFT JOIN ( " + "    SELECT "
			+ "        id.row_id, " + "        SUM(IFNULL(id.invoiced_qty,0)) AS totalDispatchedQty "
			+ "    FROM invoice_detail id " + "    INNER JOIN invoice_hdr ih ON ih.invoice_id = id.invoice_id "
			+ "    AND ih.status_id != 50 " + "    GROUP BY id.row_id " + ") inv ON inv.row_id = cd.row_id "
			+ "WHERE ch.order_status_id != 5 " + "AND ch.order_type = 'Domestic' "
			+ "AND COALESCE(cd.status,'') != 'Cancelled' AND COALESCE(cd.status,'') != 'Closed' "
			+ "AND cd.unit = :unit " + "AND (:customerId IS NULL OR ch.customer = :customerId) "
			+ "AND (:dealerId IS NULL OR ch.dealer_direct_customer = :dealerId) "
			+ "AND cd.cc_date BETWEEN :monthStartDate AND :toDate "
			+ "GROUP BY cd.product_id HAVING SUM(GREATEST(cd.quantity - IFNULL(inv.totalDispatchedQty,0),0)) > 0", nativeQuery = true)
	List<Object[]> getUnitWiseProductPendingQty(@Param("unit") String unit, @Param("customerId") Long customerId,
			@Param("dealerId") Long dealerId, @Param("monthStartDate") LocalDate monthStartDate,
			@Param("toDate") LocalDate toDate);

	// Back Log Qty
	@Query(value = "SELECT " + " cd.product_id AS productId, "
			+ " SUM(GREATEST(cd.quantity - IFNULL(inv.totalDispatchedQty, 0), 0)) AS backlogQty,pc.quality AS productName "
			+ "FROM co_detail cd " + "INNER JOIN co_hdr ch ON ch.row_id = cd.co_hdr_id "
			+ "INNER JOIN product_catalog pc ON pc.id = cd.product_id " + "LEFT JOIN ( " + "    SELECT "
			+ "        id.row_id, " + "        SUM(IFNULL(id.invoiced_qty,0)) AS totalDispatchedQty "
			+ "    FROM invoice_detail id " + "    INNER JOIN invoice_hdr ih ON ih.invoice_id = id.invoice_id "
			+ "    AND ih.status_id != 50 " + "    GROUP BY id.row_id " + ") inv ON inv.row_id = cd.row_id "
			+ "WHERE ch.order_status_id != 5 " + "AND ch.order_type = 'Domestic' "
			+ "AND COALESCE(cd.status,'') != 'Cancelled' AND COALESCE(cd.status,'') != 'Closed' "
			+ "AND cd.unit = :unit " + "AND (:customerId IS NULL OR ch.customer = :customerId) "
			+ "AND (:dealerId IS NULL OR ch.dealer_direct_customer = :dealerId) "
			+ "AND cd.cc_date BETWEEN :monthStartDate AND :backlogEndDate "
			+ "GROUP BY cd.product_id HAVING SUM(GREATEST(cd.quantity - IFNULL(inv.totalDispatchedQty,0),0)) > 0", nativeQuery = true)
	List<Object[]> getUnitWiseProductBacklogQty(@Param("unit") String unit, @Param("customerId") Long customerId,
			@Param("dealerId") Long dealerId, @Param("monthStartDate") LocalDate monthStartDate,
			@Param("backlogEndDate") LocalDate backlogEndDate);

	@Query(value = "SELECT " + "    SUM(GREATEST(cd.quantity - IFNULL(inv.totalDispatchedQty, 0), 0)) AS pendingQty "
			+ "FROM co_detail cd " + "INNER JOIN co_hdr ch ON ch.row_id = cd.co_hdr_id " + "LEFT JOIN ( "
			+ "    SELECT " + "        id.row_id, " + "        SUM(IFNULL(id.invoiced_qty, 0)) AS totalDispatchedQty "
			+ "    FROM invoice_detail id " + "    INNER JOIN invoice_hdr ih ON ih.invoice_id = id.invoice_id "
			+ "        AND ih.status_id != 50 " + "    GROUP BY id.row_id " + ") inv ON inv.row_id = cd.row_id "
			+ "WHERE ch.order_status_id != 5 " + "  AND ch.order_type = 'Domestic' "
			+ "  AND COALESCE(cd.status, '') != 'Cancelled' "
			+ "  AND cd.cc_date BETWEEN :fromDate AND :toDate", nativeQuery = true)
	Double getOverallMonthlyPendingQty(@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);

	// New------------------------------------------Unit--------------------------------------------------------------
	@Query(value = "SELECT " + " cd.unit, " + " SUM(cd.quantity) AS dispatchdoQty, "
			+ " SUM(IFNULL(inv.onTimeQty,0)) AS onTimeQty " + "FROM co_detail cd "
			+ "INNER JOIN co_hdr ch ON ch.row_id = cd.co_hdr_id " + "LEFT JOIN ( " + "    SELECT "
			+ "        id.row_id, "
			+ "        SUM(CASE WHEN ih.invoice_date = cd1.cc_date THEN IFNULL(id.invoiced_qty,0) ELSE 0 END) AS onTimeQty "
			+ "    FROM invoice_detail id " + "    INNER JOIN invoice_hdr ih ON ih.invoice_id = id.invoice_id "
			+ "    AND ih.status_id != 50 " + "    INNER JOIN co_detail cd1 ON cd1.row_id = id.row_id "
			+ "    GROUP BY id.row_id " + ") inv ON inv.row_id = cd.row_id " + "WHERE ch.order_status_id != 5 "
			+ "AND ch.order_type = 'Domestic' " + "AND COALESCE(cd.status,'') != 'Cancelled' "
			+ "AND cd.cc_date BETWEEN :fromDate AND :toDate " + "GROUP BY cd.unit "
			+ "ORDER BY cd.unit", nativeQuery = true)
	List<Object[]> getUnitWiseDispatchAndOnTime(@Param("fromDate") LocalDate fromDate,
			@Param("toDate") LocalDate toDate);

	// ---------------------------------------------Customer---------------------------------------------
	@Query(value = "SELECT " + "    ch.customer AS customerId, " + "    ch.dealer_direct_customer AS dealerId, "
			+ "    dealer.customer_name AS dealerName, " + "    cust.customer_name AS customerName, "
			+ "    SUM(cd.quantity) AS dispatchdoQty, " + "    SUM(IFNULL(inv.onTimeQty, 0)) AS onTimeQty "
			+ "FROM co_detail cd " + "INNER JOIN co_hdr ch ON ch.row_id = cd.co_hdr_id "
			+ "LEFT JOIN customer_master cust ON cust.id = ch.customer "
			+ "LEFT JOIN customer_master dealer ON dealer.id = ch.dealer_direct_customer " + "LEFT JOIN ( "
			+ "    SELECT " + "        id.row_id, "
			+ "        SUM(CASE WHEN ih.invoice_date = cd1.cc_date THEN IFNULL(id.invoiced_qty,0) ELSE 0 END) AS onTimeQty "
			+ "    FROM invoice_detail id "
			+ "    INNER JOIN invoice_hdr ih ON ih.invoice_id = id.invoice_id AND ih.status_id != 50 "
			+ "    INNER JOIN co_detail cd1 ON cd1.row_id = id.row_id " + "    GROUP BY id.row_id "
			+ ") inv ON inv.row_id = cd.row_id " + "WHERE ch.order_status_id != 5  AND ch.order_type = 'Domestic' "
			+ "AND COALESCE(cd.status,'') != 'Cancelled' " + "AND cd.unit = :unit "
			+ "AND cd.cc_date BETWEEN :fromDate AND :toDate " + "GROUP BY " + "    ch.customer, "
			+ "    ch.dealer_direct_customer, " + "    cust.customer_name, " + "    dealer.customer_name "
			+ "ORDER BY cust.customer_name", nativeQuery = true)
	List<Object[]> getCustomerUnitWiseDispatchAndOnTime(@Param("unit") String unit,
			@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);

	// --------------------------------Product----------------------------------------
	@Query(value = "SELECT " + " cd.product_id AS productId, " + " pc.quality AS productName, "
			+ " SUM(cd.quantity) AS dispatchdoQty, " + " SUM(IFNULL(inv.onTimeQty, 0)) AS onTimeQty "
			+ "FROM co_detail cd " + "INNER JOIN co_hdr ch ON ch.row_id = cd.co_hdr_id "
			+ "INNER JOIN product_catalog pc ON pc.id = cd.product_id " + "LEFT JOIN ( " + "    SELECT "
			+ "        id.row_id, "
			+ "        SUM(CASE WHEN ih.invoice_date = cd1.cc_date THEN IFNULL(id.invoiced_qty,0) ELSE 0 END) AS onTimeQty "
			+ "    FROM invoice_detail id "
			+ "    INNER JOIN invoice_hdr ih ON ih.invoice_id = id.invoice_id AND ih.status_id != 50 "
			+ "    INNER JOIN co_detail cd1 ON cd1.row_id = id.row_id " + "    GROUP BY id.row_id "
			+ ") inv ON inv.row_id = cd.row_id " + "WHERE ch.order_status_id != 5 AND ch.order_type = 'Domestic' "
			+ "AND COALESCE(cd.status,'') != 'Cancelled' " + "AND cd.unit = :unit "
			+ "AND (:customerId IS NULL OR ch.customer = :customerId) "
			+ "AND (:dealerId IS NULL OR ch.dealer_direct_customer = :dealerId) "
			+ "AND cd.cc_date BETWEEN :fromDate AND :toDate " + "GROUP BY cd.product_id, pc.quality "
			+ "ORDER BY pc.quality", nativeQuery = true)
	List<Object[]> getProductWiseDispatchAndOnTime(@Param("unit") String unit, @Param("customerId") Long customerId,
			@Param("dealerId") Long dealerId, @Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);

//	@Query(value = "SELECT " + "d.product_quality, d.gsm, d.sizea, d.sizeb, " + "SUM(d.quantity) AS total_quantity, "
//			+ "SUM(d.std_price) AS total_std_price, " + "h.order_id, " + "h.po_number ," + "d.cc_date ,"
//			+ "c.customer_name  , h.purchase_date , d.row_id " + "FROM co_detail d "
//			+ "JOIN co_hdr h ON d.co_hdr_id = h.row_id  JOIN customer_master c ON h.customer = c.id "
//			+ "WHERE h.customer IN (:customerId) " + "AND d.status = 'Open'  AND d.is_dispatched = 'No' "
//			+ "GROUP BY d.product_quality, d.gsm, d.sizea, d.sizeb, h.order_id ,h.po_number, " + "      d.cc_date, "
//			+ "       c.customer_name , h.purchase_date , d.row_id ", nativeQuery = true)
//	List<Object[]> findByCoHdrsByCustomerForDOCustomerId(@Param("customerId") Long customerId);

	@Query(value = "SELECT " + "d.product_quality, d.gsm, d.sizea, d.sizeb, d.quantity, d.std_price, "
			+ "h.order_id, h.po_number, d.cc_date, c.customer_name, h.purchase_date, d.row_id, d.balance_qty "
			+ "FROM co_detail d " + "JOIN co_hdr h ON d.co_hdr_id = h.row_id "
			+ "JOIN customer_master c ON h.customer = c.id " + "WHERE h.customer IN (:customerId) "
			+ "AND d.status = 'Open' AND d.is_dispatched = 'No' AND d.balance_qty > 0", nativeQuery = true)
	List<Object[]> findByCoHdrsByCustomerForDOCustomerId(@Param("customerId") Long customerId);

	@Query(value = "SELECT " + "d.product_quality, d.gsm, d.sizea, d.sizeb, d.quantity, d.std_price, "
			+ "h.order_id, h.po_number, d.cc_date, c.customer_name, h.purchase_date, d.row_id, d.balance_qty "
			+ "FROM co_detail d " + "JOIN co_hdr h ON d.co_hdr_id = h.row_id "
			+ "JOIN customer_master c ON h.customer = c.id " + "WHERE h.customer IN (:customerId) "
			+ "AND d.unit IN (:units) "
			+ "AND d.status = 'Open' AND d.is_dispatched = 'No' AND d.balance_qty > 0", nativeQuery = true)
	List<Object[]> findByCoHdrsByCustomerForDOCustomerId(@Param("customerId") Long customerId,
			@Param("units") List<String> units);

}
