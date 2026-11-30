package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.RequestDiscountGsm;

@Repository
public interface RequestDiscountGsmRepo extends JpaRepository<RequestDiscountGsm, Long>{

	List<RequestDiscountGsm> findByRequestDiscountDetailId(Long requestDiscountDetailId);

	void deleteByRequestDiscountProductId(Long id);

	List<RequestDiscountGsm> findByRequestDiscountProductId(Long id);

}
