package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.DeliveryTermsForCO;

@Repository
public interface DeliveryTermsForCORepo extends JpaRepository<DeliveryTermsForCO, Long>,JpaSpecificationExecutor<DeliveryTermsForCO>{

	List<DeliveryTermsForCO> findByOrderType(String orderType);

}
