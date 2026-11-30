package com.rytways.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.rytways.model.DispatchReportTracking;

@Repository
public interface DispatchTrackingReportRepo
		extends JpaRepository<DispatchReportTracking, Long>, JpaSpecificationExecutor<DispatchReportTracking> {

	Optional<DispatchReportTracking> findByIndentNoAndItemCodeAndUnit(String indentNo, String itemCode, String unit);

	void deleteByUnit(String unit);

	@Query("SELECT d FROM DispatchReportTracking d " + "WHERE d.ccDate BETWEEN :startDate AND :endDate "
			+ "AND (:unit IS NULL OR :unit = '' OR d.unit = :unit) AND (:dealerDirectCustomer IS NULL OR d.dealerDirectCustomer = :dealerDirectCustomer) "
			+ "AND (:customer IS NULL OR d.customer = :customer) "
			+ "AND (:productId IS NULL OR d.productId = :productId)  ORDER BY d.ccDate DESC")
	List<DispatchReportTracking> findWithOptionalUnit(@Param("startDate") LocalDate startDate,
			@Param("endDate") LocalDate endDate, @Param("unit") String unit,
			@Param("dealerDirectCustomer") Long dealerDirectCustomer, @Param("customer") Long customer,
			@Param("productId") Long productId);

	@Modifying
	@Transactional
	@Query("DELETE FROM DispatchReportTracking d WHERE d.coDetailId IN :coDetailIds")
	void deleteByCoDetailIdIn(@Param("coDetailIds") List<Long> coDetailIds);

	@Query("SELECT d FROM DispatchReportTracking d " + "WHERE d.ccDate BETWEEN :startDate AND :endDate "
			+ "AND (:unit IS NULL OR :unit = '' OR d.unit = :unit) AND (:dealerDirectCustomer IS NULL OR d.dealerDirectCustomer = :dealerDirectCustomer) "
			+ "AND (:customer IS NULL OR d.customer = :customer) "
			+ "AND (:productId IS NULL OR d.productId = :productId) AND d.status = 'Open'  ORDER BY d.ccDate DESC")
	List<DispatchReportTracking> findWithOptionalUnitStatusOpened(@Param("startDate") LocalDate startDate,
			@Param("endDate") LocalDate endDate, @Param("unit") String unit,
			@Param("dealerDirectCustomer") Long dealerDirectCustomer, @Param("customer") Long customer,
			@Param("productId") Long productId);

}
