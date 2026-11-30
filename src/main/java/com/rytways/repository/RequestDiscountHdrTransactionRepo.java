package com.rytways.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.RequestDiscountHeaderTransaction;

@Repository
public interface RequestDiscountHdrTransactionRepo
		extends JpaRepository<RequestDiscountHeaderTransaction, Long>{

	List<RequestDiscountHeaderTransaction> findByRequestDiscountStatusId(Long requestDiscountStatusId);

	List<RequestDiscountHeaderTransaction> findByDealerDirectCustomerAndRequestDiscountApprovalStatusId(Long dealerDirectCustomer,
			Long requestDiscountApprovalStatusId);

	List<RequestDiscountHeaderTransaction> findByDealerDirectCustomer(Long customerId);

	RequestDiscountHeaderTransaction findByRequestDiscountIdAndVersion(Long requestDiscountId, int version);

	RequestDiscountHeaderTransaction findTopByRequestDiscountIdOrderByVersionDesc(Long requestDiscountId);

	List<RequestDiscountHeaderTransaction> findByRequestDiscountIdOrderByVersionDesc(Long requestDiscountId);

}
