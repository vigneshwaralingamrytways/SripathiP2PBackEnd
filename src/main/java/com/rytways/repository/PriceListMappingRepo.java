package com.rytways.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.PriceListMapping;

@Repository
public interface PriceListMappingRepo extends JpaRepository<PriceListMapping, Long>{

	List<PriceListMapping> findByCustomerId(Long customerId);

	Optional<PriceListMapping> findByCustomerIdAndProductCategoryId(Long getDealerOrCustomerId, Long productCategoryId);

	long countByCustomerId(Long customerId);

}
