package com.rytways.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.RequestDiscountHeader;

@Repository
public interface RequestDiscountHdrRepo
		extends JpaRepository<RequestDiscountHeader, Long>, JpaSpecificationExecutor<RequestDiscountHeader> {

	List<RequestDiscountHeader> findByRequestDiscountStatusId(Long requestDiscountStatusId);

	List<RequestDiscountHeader> findByDealerDirectCustomerAndRequestDiscountApprovalStatusIdAndRequestDiscountStatusId(
			Long dealerDirectCustomer, Long requestDiscountApprovalStatusId, Long requestDiscountStatusId);

	List<RequestDiscountHeader> findByDealerDirectCustomer(Long customerId);

	@Modifying
	@Query("UPDATE RequestDiscountHeader r " + "SET r.requestDiscountStatusId = 20 "
			+ "WHERE r.requestDiscountStatusId = 10 " + "AND r.applicableToDate < :today")
	int markExpired(@Param("today") LocalDate today);

	List<RequestDiscountHeader> findByRequestDiscountStatusIdAndRequestDiscountApprovalStatusIdNot(Long i, Long j);

	List<RequestDiscountHeader> findByDealerDirectCustomerAndRequestDiscountStatusId(Long customerId, long l);

	@Query("SELECT h FROM RequestDiscountHeader h LEFT JOIN RequestDiscountDetail r ON r.requestDiscountId = h.requestDiscountId "
			+ "WHERE h.customer = :customerId AND h.dealerDirectCustomer = :dealerId "
			+ "AND h.applicableFromDate <= :endDate " + "AND h.applicableToDate >= :startDate "
			+ "AND h.requestDiscountApprovalStatusId = 60" // example: Approved
			+ " And r.discountMode = 'Credit Note'")
	List<RequestDiscountHeader> findActiveDiscounts(@Param("customerId") Long customerId,
			@Param("dealerId") Long dealerId, @Param("startDate") LocalDate startDate,
			@Param("endDate") LocalDate endDate);

	@Query("SELECT h FROM RequestDiscountHeader h "
			+ "LEFT JOIN RequestDiscountDetail r ON r.requestDiscountId = h.requestDiscountId "
			+ "WHERE h.customer = :customer " + "AND h.dealerDirectCustomer = :dealerDirectCustomer "
			+ "AND h.applicableToDate >= :invoiceDate " + "AND h.requestDiscountApprovalStatusId = 60 "
			+ "AND r.discountMode = 'Credit Note' "
			+ "AND (CASE WHEN h.discountName = 'Others' THEN h.discountName1 ELSE h.discountName END) IN ('Cash Discount','CD')"
			+ " ORDER BY h.requestDiscountId DESC")
	List<RequestDiscountHeader> findCreditNoteByDealerCustomer(Long dealerDirectCustomer, Long customer,
			@Param("invoiceDate") LocalDate invoiceDate);

}
