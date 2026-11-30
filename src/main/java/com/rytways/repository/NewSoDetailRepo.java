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

import com.rytways.model.SoDetail;

@Repository
public interface NewSoDetailRepo extends JpaRepository<SoDetail, Long>, JpaSpecificationExecutor<SoDetail> {

	@Query("SELECT COALESCE(SUM(c.quantity), 0) " + "FROM SoDetail c "
			+ "WHERE c.unit = :unit AND (:fromDate IS NULL OR c.soHdr.purchaseDate >= :fromDate) AND (:toDate IS NULL OR c.soHdr.purchaseDate <= :toDate) ")
	Double findTotalBookedByUnit(@Param("unit") String unit, @Param("fromDate") LocalDate fromDate,
			@Param("toDate") LocalDate toDate);

	@Query("SELECT c.productQuality,COALESCE(SUM(c.quantity), 0) " + "FROM SoDetail c "
			+ "WHERE c.unit = :unit AND (:fromDate IS NULL OR c.soHdr.purchaseDate >= :fromDate) AND (:toDate IS NULL OR c.soHdr.purchaseDate <= :toDate) GROUP BY c.productQuality")
	List<Object[]> findTotalBookedByUnitGroupByProduct(@Param("unit") String unit,
			@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);

	@Query("SELECT c.gsm,COALESCE(SUM(c.quantity), 0) " + "FROM SoDetail c "
			+ "WHERE c.unit = :unit AND UPPER(c.productQuality) =UPPER(:productQuality) AND (:fromDate IS NULL OR c.soHdr.purchaseDate >= :fromDate) AND (:toDate IS NULL OR c.soHdr.purchaseDate <= :toDate) GROUP BY c.gsm")
	List<Object[]> findTotalBookedByUnitAndQualityGroupByGsm(@Param("unit") String unit,
			@Param("productQuality") String productQuality, @Param("fromDate") LocalDate fromDate,
			@Param("toDate") LocalDate toDate);

	@Query("SELECT c.sizeA, c.sizeB, COALESCE(SUM(c.quantity), 0) " + "FROM SoDetail c "
			+ "WHERE c.unit = :unit AND UPPER(c.productQuality) = UPPER(:productQuality) AND c.gsm = :gsm AND "
			+ "(:fromDate IS NULL OR c.soHdr.purchaseDate >= :fromDate) AND (:toDate IS NULL OR c.soHdr.purchaseDate"
			+ " <= :toDate) GROUP BY c.sizeA, c.sizeB")
	List<Object[]> findTotalBookedByUnitAndQualityAndGsmGroupBySizeAAndSizeB(@Param("unit") String unit,
			@Param("productQuality") String productQuality, @Param("gsm") BigDecimal gsm,
			@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);

	@Query(value = "SELECT d.so_no, SUM(c.quantity) " + "FROM so_detail c " + "JOIN so_hdr d ON d.row_id = c.so_hdr_id "
			+ "WHERE c.unit = :unit AND d.purchase_date BETWEEN :fromDate "
			+ "AND :toDate GROUP BY d.so_no", nativeQuery = true)
	List<Object[]> findTotalBookedByUnitAndCustomer(@Param("unit") String unit, @Param("fromDate") LocalDate fromDate,
			@Param("toDate") LocalDate toDate);

	List<SoDetail> findBySoHdr_RowId(Long soHdrId);

	@Query("SELECT " + "h.soNo, " + "d.itemCode, " + "d.quantity, " + "d.gsm, " + "d.sizeA, " + "d.sizeB, "
			+ "d.ccDate, " + "d.modeOfPacking, " + "d.productId, " + "h.customer, " + "h.dealerDirectCustomer, "
			+ "h.billTo, h.orderId, h.purchaseDate, h.poNumber, h.deliveryAddress " + "FROM SoDetail d "
			+ "JOIN d.soHdr h " + "WHERE d.unit = :unit")
	List<Object[]> findRequiredDataByUnit(@Param("unit") String unit);

	Optional<SoDetail> findByCoDetId(Long coDetId);

}
