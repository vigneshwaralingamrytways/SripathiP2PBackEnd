package com.rytways.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.rytways.model.RequestDiscountProduct;

@Repository
public interface RequestDiscountProductRepo extends JpaRepository<RequestDiscountProduct, Long> {

	List<RequestDiscountProduct> findByRequestDiscountDetailId(Long requestDiscountDetailId);

	void deleteByRequestDiscountDetailIdAndProductIdIn(Long requestDiscountDetailId, Set<Long> productId);

	@Query("SELECT rdp.productId FROM RequestDiscountProduct rdp WHERE rdp.requestDiscountDetailId = :requestDiscountDetailId")
	List<Long> findProductIdsByRequestDiscountDetailId(Long requestDiscountDetailId);

}
