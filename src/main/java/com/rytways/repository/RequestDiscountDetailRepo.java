package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.rytways.model.RequestDiscountDetail;

@Repository
public interface RequestDiscountDetailRepo extends JpaRepository<RequestDiscountDetail, Long> {

	List<RequestDiscountDetail> findByRequestDiscountId(Long requestDiscountId);

	@Query("SELECT d FROM RequestDiscountDetail d " + "JOIN d.requestDiscountHeader h "
			+ "WHERE (h.customer = :customer AND h.dealerDirectCustomer = :dealerDirectCustomer) "
			+ "AND h.productCategoryId = :productCategoryId "
			+ "AND ( (h.discountName = 'Others' AND h.discountName1 = :discountName) "
			+ "   OR (h.discountName <> 'Others' AND h.discountName = :discountName) ) "
			+ "AND h.requestDiscountApprovalStatusId != 40 " + "AND h.applicableFromDate <= CURRENT_DATE "
			+ "AND (h.applicableToDate IS NULL OR h.applicableToDate >= CURRENT_DATE) ") // ? space added
	List<RequestDiscountDetail> findPotentialDuplicates(@Param("customer") Long customer,
			@Param("dealerDirectCustomer") Long dealerDirectCustomer,
			@Param("productCategoryId") Long productCategoryId, @Param("discountName") String discountName);

	List<RequestDiscountDetail> findByRequestDiscountIdInAndDiscountMode(List<Long> hdrIds, String string);

	List<RequestDiscountDetail> findByRequestDiscountIdIn(List<Long> reqHdrIds);

}
