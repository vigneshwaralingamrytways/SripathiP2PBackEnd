package com.rytways.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.CoHdr;

@Repository
public interface CoHdrRepo extends JpaRepository<CoHdr, Long>, JpaSpecificationExecutor<CoHdr> {

	List<CoHdr> findByDealerDirectCustomer(Long customerId);

	List<CoHdr> findByDealerDirectCustomerIn(List<Long> custIds);

//	@Query(
//			  value = "SELECT * FROM co_hdr " +
//			          "ORDER BY CASE WHEN po_number IS NULL OR po_number = '' THEN 1 ELSE 0 END, po_number",
//			  nativeQuery = true
//			)
//	List<CoHdr> findAllOrderByPoNumberWithNullsLast();

	@Query(value = "SELECT * FROM co_hdr " + "ORDER BY purchase_date DESC", nativeQuery = true)
	List<CoHdr> findAllOrderByPurchaseDateDesc();

	List<CoHdr> findByDealers_UserId(int userId);

	List<CoHdr> findByOrderStatusIdNot(long l);

	List<CoHdr> findAllByOrderByRowIdDesc();

	List<CoHdr> findByDealerDirectCustomerOrderByRowIdDesc(Long customerId);

	List<CoHdr> findByDealers_UserIdOrderByRowIdDesc(int userId);

//	@Query("SELECT DISTINCT(h.orderId), c.customerName FROM CoHdr h JOIN CustomerMaster c ON h.dealerDirectCustomer = "
//			+ "c.id JOIN CoDetail d ON h.rowId = d.coHdrId"
//			+ "WHERE d.unit =:unit AND h.purchaseDate BETWEEN :fromDate AND :toDate")
//	List<Object[]> getOrderCustomerMapping(@Param("unit") String unit, @Param("fromDate") LocalDate fromDate,
//			@Param("toDate") LocalDate toDate);

	@Query("SELECT DISTINCT h.orderId, c.customerName " + "FROM CoHdr h "
			+ "JOIN CustomerMaster c ON h.dealerDirectCustomer = c.id " + "JOIN CoDetail d ON h.rowId = d.coHdr.rowId "
			+ "WHERE d.unit IN :unit " + "AND h.purchaseDate BETWEEN :fromDate AND :toDate AND h.orderStatusId != 5")
	List<Object[]> getOrderCustomerMapping(@Param("unit") List<String> unit, @Param("fromDate") LocalDate fromDate,
			@Param("toDate") LocalDate toDate);

	@Query("SELECT DISTINCT h.orderId, c.customerName, p.quality " + "FROM CoHdr h "
			+ "JOIN CustomerMaster c ON h.dealerDirectCustomer = c.id "
			+ "LEFT JOIN CoDetail d ON h.rowId = d.coHdr.rowId " + "LEFT JOIN ProductCatalog p ON d.productId = p.id "
			+ "WHERE d.unit IN :units AND h.purchaseDate BETWEEN :fromDate AND :toDate "
			+ "AND (:customer IS NULL OR c.customerName = :customer) AND (:region IS NULL OR c.region"
			+ " = :region) AND h.orderStatusId !=5 ")
	List<Object[]> getOrderCustomerProductMapping(@Param("units") List<String> units,
			@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate,
			@Param("customer") String customer, @Param("region") String region);

	@Query("SELECT DISTINCT h.orderId, c.customerName, p.quality,d.gsm " + "FROM CoHdr h "
			+ "JOIN CustomerMaster c ON h.dealerDirectCustomer = c.id "
			+ "LEFT JOIN CoDetail d ON h.rowId = d.coHdr.rowId " + "LEFT JOIN ProductCatalog p ON d.productId = p.id "
			+ "WHERE d.unit IN :units AND h.purchaseDate BETWEEN :fromDate AND :toDate  AND p.quality =:quality "
			+ "AND (:customer IS NULL OR c.customerName = :customer) ")
	List<Object[]> getOrderCustomerProductGsmMapping(@Param("units") List<String> units,
			@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate,
			@Param("customer") String customer, @Param("quality") String quality);

//	@Query("SELECT DISTINCT h.orderId FROM CoHdr h " + "JOIN CustomerMaster c ON h.dealerDirectCustomer = c.id "
//			+ "JOIN CoDetail d ON h.rowId = d.coHdr.rowId "
//			+ "WHERE d.unit =:unit AND h.purchaseDate BETWEEN :fromDate AND :toDate AND h.orderStatusId != 5")
//	List<String> getOrderByUnit(@Param("unit") String unit, @Param("fromDate") LocalDate fromDate,
//			@Param("toDate") LocalDate toDate);
	@Query("SELECT DISTINCT s.soNo " + "FROM CoHdr h " + "JOIN CoDetail d ON d.coHdr.rowId = h.rowId "
			+ "JOIN SoHdr s ON s.orderId = h.orderId " + "WHERE d.unit = :unit "
			+ "AND h.purchaseDate BETWEEN :fromDate AND :toDate " + "AND h.orderStatusId <> 5")
	List<String> getSoNosByUnitAndDate(@Param("unit") String unit, @Param("fromDate") LocalDate fromDate,
			@Param("toDate") LocalDate toDate);

	@Query("SELECT DISTINCT h.orderId " + "FROM CoHdr h " + "LEFT JOIN CoDetail d ON h.rowId = d.coHdr.rowId "
			+ "WHERE d.unit =:unit AND h.purchaseDate BETWEEN :fromDate AND :toDate ")
	List<String> getOrderUnitProductMapping(@Param("unit") String unit, @Param("fromDate") LocalDate fromDate,
			@Param("toDate") LocalDate toDate);

	@Query("SELECT DISTINCT h.orderId " + "FROM CoHdr h " + "LEFT JOIN CoDetail d ON h.rowId = d.coHdr.rowId "
			+ "JOIN ProductCatalog p ON d.productId = p.id "
			+ "WHERE d.unit =:unit AND p.quality =:product AND h.purchaseDate BETWEEN :fromDate AND :toDate ")
	List<String> getOrderUnitProductGsmMapping(@Param("unit") String unit, @Param("fromDate") LocalDate fromDate,
			@Param("toDate") LocalDate toDate, @Param("product") String product);

	@Query("SELECT DISTINCT h.orderId " + "FROM CoHdr h " + "LEFT JOIN CoDetail d ON h.rowId = d.coHdr.rowId "
			+ "JOIN ProductCatalog p ON d.productId = p.id "
			+ "WHERE d.unit =:unit AND p.quality =:product AND d.gsm =:gsm AND h.purchaseDate BETWEEN :fromDate"
			+ " AND :toDate ")
	List<String> getOrderUnitProductGsmSizeMapping(@Param("unit") String unit, @Param("fromDate") LocalDate fromDate,
			@Param("toDate") LocalDate toDate, @Param("product") String product, @Param("gsm") BigDecimal gsm);

	@Query("SELECT DISTINCT h.orderId, c.customerName, p.quality,d.gsm,d.sizeA,d.sizeB " + "FROM CoHdr h "
			+ "JOIN CustomerMaster c ON h.dealerDirectCustomer = c.id "
			+ "LEFT JOIN CoDetail d ON h.rowId = d.coHdr.rowId " + "LEFT JOIN ProductCatalog p ON d.productId = p.id "
			+ "WHERE d.unit IN :units AND h.purchaseDate BETWEEN :fromDate AND :toDate  AND p.quality =:quality "
			+ "AND (:customer IS NULL OR c.customerName = :customer) AND d.gsm=:gsm  AND h.orderStatusId != 5")
	List<Object[]> getOrderCustomerProductGsmSizeMapping(@Param("units") List<String> units,
			@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate,
			@Param("customer") String customer, @Param("quality") String quality, @Param("gsm") BigDecimal gsm);

	@Query("SELECT DISTINCT h.orderId " + "FROM CoHdr h " + "JOIN CustomerMaster c ON h.dealerDirectCustomer = c.id "
			+ "LEFT JOIN CoDetail d ON h.rowId = d.coHdr.rowId "
			+ "WHERE d.unit IN :units AND h.purchaseDate BETWEEN :fromDate AND :toDate  AND c.region =:region "
			+ " AND h.orderStatusId != 5")
	List<String> getOrderRegionByUnit(@Param("region") String region, @Param("units") List<String> units,
			@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);

	@Query("SELECT DISTINCT h.orderId, c.customerName, p.quality,d.gsm " + "FROM CoHdr h "
			+ "JOIN CustomerMaster c ON h.dealerDirectCustomer = c.id "
			+ "LEFT JOIN CoDetail d ON h.rowId = d.coHdr.rowId " + "LEFT JOIN ProductCatalog p ON d.productId = p.id "
			+ "WHERE d.unit IN :units AND h.purchaseDate BETWEEN :fromDate AND :toDate  AND p.quality =:quality "
			+ "AND (:customer IS NULL OR c.customerName = :customer) "
			+ "AND (:region IS NULL OR c.region = :region)  AND h.orderStatusId != 5")
	List<Object[]> getOrderCustomerProductGsmRegionMapping(@Param("units") List<String> units,
			@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate,
			@Param("customer") String customer, @Param("quality") String quality, @Param("region") String region);

	List<CoHdr> findByDealers_UserIdInOrderByRowIdDesc(List<Integer> userIds);

	List<CoHdr> findByDealerDirectCustomerInOrderByRowIdDesc(List<Long> dealerIds);

	@Query("SELECT DISTINCT h FROM CoHdr h " + "JOIN h.coDetails d " + "WHERE h.dealerDirectCustomer IN :dealerIds "
			+ "AND d.unit IN :machines " + "ORDER BY h.rowId DESC")
	List<CoHdr> findByDealerAndMachine(@Param("dealerIds") List<Long> dealerIds,
			@Param("machines") List<String> machines);

	@Query("SELECT DISTINCT h FROM CoHdr h " + "WHERE h.dealerDirectCustomer IN :dealerIds "
			+ "AND h.productCategoryId IN :productCategoryIds " + "ORDER BY h.rowId DESC")
	List<CoHdr> findByDealerAndProductCategoryIds(@Param("dealerIds") List<Long> dealerIds,
			@Param("productCategoryIds") List<Long> productCategoryIds);

	@Query(value = "SELECT DISTINCT h.* " + "FROM co_hdr h " + "JOIN sales_exe_cust_mapping m "
			+ "  ON m.customer_id = h.dealer_direct_customer " + " AND m.product_category_id = h.product_category_id "
			+ "WHERE m.user_id = :userId " + "AND (:orderStatusId IS NULL OR h.order_status_id = :orderStatusId)"
			+ "ORDER BY h.row_id DESC", nativeQuery = true)
	List<CoHdr> findOrdersByCustomerAndProductCategory(@Param("userId") int userId,
			@Param("orderStatusId") Long orderStatusId);

	@Query(value = "SELECT DISTINCT h.* " + "FROM co_hdr h " + "JOIN sales_exe_cust_mapping m "
			+ "  ON m.customer_id = h.dealer_direct_customer " + " AND m.product_category_id = h.product_category_id "
			+ "WHERE m.user_id = :userId " + "AND (:orderStatusId IS NULL OR h.order_status_id <> :orderStatusId) "
			+ "AND h.purchase_date BETWEEN :startDate AND :endDate " + "ORDER BY h.row_id DESC", nativeQuery = true)
	List<CoHdr> findOrdersByCustomerAndProductCategoryAndDate(@Param("userId") int userId,
			@Param("orderStatusId") Long orderStatusId, @Param("startDate") LocalDate startDate,
			@Param("endDate") LocalDate endDate);

//	List<CoHdr> findDistinctByOrderStatusIdAndCoDetails_UnitIn(@Param("orderStatusId") Long orderStatusId ,List<String> machines);

	@Query("SELECT h " + "FROM CoHdr h " + "WHERE EXISTS ( " + "   SELECT 1 " + "   FROM CoDetail d "
			+ "   WHERE d.coHdr = h " + "     AND d.unit IN :machines " + ") "
			+ "AND (:orderStatusId IS NULL OR h.orderStatusId = :orderStatusId)")
	List<CoHdr> findByOrderStatusAndMachines(@Param("orderStatusId") Long orderStatusId,
			@Param("machines") List<String> machines);

	List<CoHdr> findByProformaInvoiceHdrId(Long proformaInvoiceHdrId);

	List<CoHdr> findByOrderStatusIdOrderByRowIdDesc(Long orderStatusId);

	@Query("SELECT h " + "FROM CoHdr h " + "WHERE (:orderStatusId IS NULL OR h.orderStatusId = :orderStatusId) "
			+ "ORDER BY h.rowId DESC")
	List<CoHdr> findAllByStatusOrderByRowIdDesc(@Param("orderStatusId") Long orderStatusId);

	@Query("SELECT h " + "FROM CoHdr h " + "WHERE (:orderStatusId IS NULL OR h.orderStatusId = :orderStatusId) "
			+ "AND h.purchaseDate BETWEEN :startDate AND :endDate " + "ORDER BY h.rowId DESC")
	List<CoHdr> findAllByStatusOrderByRowIdDesc(@Param("orderStatusId") Long orderStatusId,
			@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

	List<CoHdr> findByOrderStatusIdNotAndPurchaseDateBetweenOrderByRowIdDesc(Long orderStatusId, LocalDate lastWeekDate,
			LocalDate today);

	List<CoHdr> findByDealerDirectCustomerAndPurchaseDateBetweenOrderByRowIdDesc(Long customerId,
			LocalDate lastWeekDate, LocalDate today);

	List<CoHdr> findByOrderStatusIdAndPurchaseDateBetweenOrderByRowIdDesc(Long orderStatusId, LocalDate lastWeekDate,
			LocalDate today);

	List<CoHdr> findAllByPurchaseDateBetweenOrderByRowIdDesc(LocalDate lastWeekDate, LocalDate today);

	List<CoHdr> findByOrderStatusIdInAndPurchaseDateBetweenOrderByPurchaseDateDesc(List<Long> orderStatusIds,
			LocalDate startDate, LocalDate endDate);

	List<CoHdr> findByOrderTypeAndDnStatusOrderByRowIdDesc(String orderType, String dnStatus);

	List<CoHdr> findByDealerDirectCustomerAndPurchaseDateGreaterThanEqualOrderByRowIdDesc(Long customerId,
			LocalDate sevenDaysAgo);

}
