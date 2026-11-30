package com.rytways.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.SoHdr;

@Repository
public interface NewSoHdrRepo extends JpaRepository<SoHdr, Long>, JpaSpecificationExecutor<SoHdr> {

	List<SoHdr> findByPurchaseDateAfterOrderByPurchaseDateDesc(LocalDate twoMonthsAgo);

	Optional<SoHdr> findByCoHdrIdAndUnitAndCcDate(Long rowId, String unit, LocalDate ccDate);

	List<SoHdr> findByPurchaseDateAfterAndDealers_UserId(LocalDate twoMonthsAgo, int userId);

	List<SoHdr> findByPurchaseDateAfterAndDealerDirectCustomer(LocalDate twoMonthsAgo, Long customerId);

	List<SoHdr> findByPurchaseDateAfterOrderByRowIdDesc(LocalDate twoMonthsAgo);

	@Query(value = "SELECT DISTINCT h.* " + "FROM so_hdr h " + "JOIN sales_exe_cust_mapping m "
			+ "  ON m.customer_id = h.dealer_direct_customer " + " AND m.product_category_id = h.product_category_id "
			+ "WHERE m.user_id = :userId " + "ORDER BY h.row_id DESC", nativeQuery = true)
	List<SoHdr> findByPurchaseDateAfterAndDealers_UserIdOrderByRowIdDesc(int userId);

	@Query(value = "SELECT DISTINCT h.* " + "FROM so_hdr h " + "JOIN sales_exe_cust_mapping m "
			+ "  ON m.customer_id = h.dealer_direct_customer " + " AND m.product_category_id = h.product_category_id "
			+ "WHERE m.user_id = :userId " + "AND h.purchase_date >= :twoMonthsAgo "
			+ "ORDER BY h.row_id DESC", nativeQuery = true)
	List<SoHdr> findByPurchaseDateAfterAndDealersUserIdOrderByRowIdDesc(@Param("twoMonthsAgo") LocalDate twoMonthsAgo,
			@Param("userId") int userId);

	List<SoHdr> findByPurchaseDateAfterAndDealerDirectCustomerOrderByRowIdDesc(LocalDate twoMonthsAgo, Long customerId);

	@Query("SELECT DISTINCT h.soNo, c.customerName FROM SoHdr h JOIN CustomerMaster c ON h.dealerDirectCustomer = c.id "
			+ "WHERE h.orderId IN :orderIds")
	List<Object[]> getOrderCustomerMapping(@Param("orderIds") List<String> orderIds);

	@Query("SELECT DISTINCT h.soNo, c.customerName,p.quality FROM SoHdr h JOIN CustomerMaster c ON "
			+ "h.dealerDirectCustomer = c.id JOIN SoDetail s ON h.rowId = s.soHdr.rowId "
			+ "JOIN ProductCatalog p ON p.id =s.productId " + "WHERE h.orderId IN :orderIds")
	List<Object[]> getOrderCustomerAndProductMapping(@Param("orderIds") List<String> orderIds);

	@Query("SELECT DISTINCT h.soNo, c.customerName,p.quality,s.gsm FROM SoHdr h JOIN CustomerMaster c ON "
			+ "h.dealerDirectCustomer = c.id JOIN SoDetail s ON h.rowId = s.soHdr.rowId "
			+ "JOIN ProductCatalog p ON p.id =s.productId " + "WHERE h.orderId IN :orderIds")
	List<Object[]> getOrderCustomerAndProductAndGsmMapping(@Param("orderIds") List<String> orderIds);

	@Query("SELECT DISTINCT h.soNo FROM SoHdr h " + "WHERE h.orderId IN :orderIds")
	List<String> getOrderByUnit(@Param("orderIds") List<String> orderIds);

	@Query("SELECT DISTINCT h.soNo, c.customerName,p.quality,s.gsm,s.sizeA,s.sizeB FROM SoHdr h JOIN CustomerMaster c ON "
			+ "h.dealerDirectCustomer = c.id JOIN SoDetail s ON h.rowId = s.soHdr.rowId "
			+ "JOIN ProductCatalog p ON p.id =s.productId " + "WHERE h.orderId IN :orderIds")
	List<Object[]> getOrderCustomerAndProductAndGsmAndSizeMapping(@Param("orderIds") List<String> orderIds);

	List<SoHdr> findByCoHdrId(Long coHdrId);

	@Query(" SELECT h.soNo" + " FROM SoHdr h " + "JOIN SoDetail d ON d.soHdr.rowId = h.rowId"
			+ " WHERE h.coHdrId = :coHdrId" + " AND LOWER(d.itemCode) = LOWER(:itemCode)" + " AND d.crDate = :crDate")
	List<String> findSoNosByCoHdrIdAndItemCodeAndCrDate(@Param("coHdrId") Long coHdrId,
			@Param("itemCode") String itemCode, @Param("crDate") LocalDate crDate);

	Page<SoHdr> findByPurchaseDateAfterAndOrderStatusIdOrderByRowIdDesc(LocalDate date, Long orderStatusId,
			Pageable pageable);

	Page<SoHdr> findByPurchaseDateAfterAndDealerDirectCustomerAndOrderStatusIdOrderByRowIdDesc(LocalDate date,
			Long dealerDirectCustomer, Long orderStatusId, Pageable pageable);
}
