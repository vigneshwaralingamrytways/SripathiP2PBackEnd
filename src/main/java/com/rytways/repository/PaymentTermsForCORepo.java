package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.rytways.model.PaymentTermsForCO;

@Repository
public interface PaymentTermsForCORepo extends JpaRepository<PaymentTermsForCO, Long>,JpaSpecificationExecutor<PaymentTermsForCO>{

	List<PaymentTermsForCO> findByOrderType(String orderType);

}
