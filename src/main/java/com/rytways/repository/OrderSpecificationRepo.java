package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.OrderSpecification;

@Repository
public interface OrderSpecificationRepo extends JpaRepository<OrderSpecification, Long>{

	OrderSpecification findByOrderTypeAndProductCategoryIdAndModeOfPacking(String orderType, Long productCategoryId,
			String modeOfPacking);

	List<OrderSpecification> findByOrderTypeAndProductCategoryId(String string, Long productCategoryId);

//	List<OrderSpecification> findByProformaInvoiceHdrId(Long proformaInvoiceHdrId);
    
//	@Query(value = "SELECT field_name, field_type, label, options FROM order_specification WHERE order_type = :orderType AND product_category_id = :productCategoryId AND mode_of_packing = :modeOfPacking", nativeQuery = true)
//	List<Map<String, Object>> findSpecFields(
//	        @Param("orderType") String orderType,
//	        @Param("productCategoryId") Long productCategoryId,
//	        @Param("modeOfPacking") String modeOfPacking);
//	List<Map<String, Object>> findByOrderTypeAndProductCategoryIdAndModeOfPacking(String orderType, Long productCategoryId,
//			String modeOfPacking);

}
