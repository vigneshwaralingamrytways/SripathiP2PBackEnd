package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.SalesExeCustMapping;

@Repository
public interface SalesExeCustMappingRepo extends JpaRepository<SalesExeCustMapping, Long>{

	List<SalesExeCustMapping> findByCustomerId(Long customerId);

	List<SalesExeCustMapping> findByUserId(int userId);

	List<SalesExeCustMapping> findByCustomerIdIn(List<Long> dealerIds);

	List<SalesExeCustMapping> findByCustomerIdAndProductCategoryId(Long dealerDirectCustomer, Long productCategoryId);

}
